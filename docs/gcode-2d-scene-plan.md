# Multi-Repo Plan: 2D G-Code Scene Proto & gRPC Preview

Replace `ktcnc`'s brittle `bin/rs274` stdout text scraping and Kotlin canonical state machine with a typed **2D Scene protobuf** generated directly from LinuxCNC's C++ `rs274` Python extension (`gcode.parse`) inside `linuxcnc-grpc`.

## End-to-End Flow

```mermaid
flowchart LR
    NGC[".ngc file or G-code text"] --> RPC["linuxcnc-grpc\nPreviewGCode(PreviewGCodeRequest)"]
    RPC --> Canon["ProtoCanon (Python)\ngcode.parse() + rs274"]
    Canon --> Proto["Scene2D proto\n(Line2D, Arc2D, Bounds2D, Diagnostics)"]
    Proto --> UI["ktcnc Compose Canvas\nPathActor (direct drawPath / drawArc)"]
```

---

## Phase 1: `linuxcnc-proto` (Schema & RPC Contract)

### Commit 1.1: Add `proto/linuxcnc/preview/scene_2d.proto`
Create `proto/linuxcnc/preview/scene_2d.proto` and `proto/linuxcnc/preview/BUILD.bazel`:

```protobuf
syntax = "proto3";

package linuxcnc.preview;

import "proto/linuxcnc/status/common.proto";

option java_package = "ro.dragossusi.proto.linuxcnc.preview";
option java_multiple_files = true;

enum Plane {
  PLANE_UNSPECIFIED = 0;
  PLANE_XY = 1; // G17 (mill: u=X, v=Y)
  PLANE_XZ = 2; // G18 (lathe: u=X, v=Z)
  PLANE_YZ = 3; // G19 (u=Y, v=Z)
}

enum MoveType {
  MOVE_TYPE_UNSPECIFIED = 0;
  MOVE_TYPE_TRAVERSE = 1;  // G0 rapid
  MOVE_TYPE_FEED = 2;      // G1 / G2 / G3 cutting feed
  MOVE_TYPE_THREADING = 3; // G33 / G76 synchronized spindle feed
  MOVE_TYPE_PROBE = 4;     // G38.x
}

message Point2D {
  double x = 1; // 1st plane axis (for PLANE_XZ lathe: X radius or diameter per radius_mode)
  double y = 2; // 2nd plane axis (for PLANE_XZ lathe: Z)
}

message Bounds2D {
  double min_x = 1;
  double max_x = 2;
  double min_y = 3;
  double max_y = 4;
}

message Line2D {
  Point2D start = 1;
  Point2D end = 2;
}

message Arc2D {
  Point2D start = 1;
  Point2D end = 2;
  Point2D center = 3;
  double radius = 4;
  // Angles in radians on the 2D plane (atan2(y - cy, x - cx)); signed sweep_angle_rad
  // avoids CW/CCW trigonometry bugs in clients (Compose Canvas / Skia).
  double start_angle_rad = 5;
  double sweep_angle_rad = 6;
}

message PathPrimitive {
  uint32 line_number = 1; // 1-based source .ngc line number
  MoveType move_type = 2;
  int32 tool_number = 3;
  oneof geometry {
    Line2D line = 4;
    Arc2D arc = 5;
  }
}

message ParseDiagnostic {
  uint32 line_number = 1;
  string message = 2;
  bool is_error = 3;
}

message Scene2D {
  Plane plane = 1;
  status.LengthUnit units = 2;
  Bounds2D bounds = 3;
  repeated PathPrimitive primitives = 4;
  repeated ParseDiagnostic diagnostics = 5;
}
```

Add `proto/linuxcnc/preview/BUILD.bazel` exporting:
- `scene_2d_proto` (`proto_library`, dep: `//proto/linuxcnc/status:common_proto`)
- `scene_2d_py_proto` (`py_proto_library`)
- `scene_2d_cc_proto` (`cc_proto_library`)

### Commit 1.2: Add `PreviewGCode` RPC to `proto/linuxcnc/linuxcnc.proto`
- Import `"proto/linuxcnc/preview/scene_2d.proto"`.
- Add `//proto/linuxcnc/preview:scene_2d_proto` to `linuxcnc_proto` deps in `proto/linuxcnc/BUILD.bazel` (Kotlin targets in `proto/linuxcnc/kt/BUILD.bazel` pick it up automatically via `linuxcnc_proto`).
- Add to `service LinuxCnc`:
  ```protobuf
  // G-code 2D preview
  rpc PreviewGCode(PreviewGCodeRequest) returns (preview.Scene2D);
  ```
- Add request message:
  ```protobuf
  message PreviewGCodeRequest {
    oneof source {
      string file_path = 1;
      string gcode_content = 2; // preview unsaved conversational G-code
    }
    // Target 2D projection plane (defaults to PLANE_XZ for lathe if unspecified).
    preview.Plane plane = 3;
    // Optional: include tool table / active G5x offsets from live LinuxCNC state.
    bool apply_active_offsets = 4;
  }
  ```
- **Verification:** `bazel build //...` and `bazel test //...` in `linuxcnc-proto`. Push commit and note the SHA for `linuxcnc-grpc` and `ktcnc`.

---

## Phase 2: `linuxcnc-grpc` (Python `gcode.parse` → `Scene2D` RPC)

### Commit 2.1: Bump `linuxcnc_proto` & Add Backend Interface
- Update `linuxcnc_proto` override/commit in `linuxcnc-grpc/MODULE.bazel`.
- In `python/backend/interfaces.py`:
  - Add `preview_gcode(file_path: str | None, gcode_content: str | None, plane: int, apply_active_offsets: bool) -> Scene2DSnapshot` (or return `scene_2d_pb2.Scene2D` directly) to the backend `Protocol`.
- In `python/backend/fake_backend.py`:
  - Implement deterministic fake `preview_gcode(...)` returning a configurable `Scene2D` (or raising `NotFoundError` / `InvalidArgumentError`) for integration tests.

### Commit 2.2: Implement `ProtoCanon` (`python/preview/gcode_previewer.py`)
- Create `python/preview/gcode_previewer.py` + `python/preview/BUILD.bazel`:
  - Implement `ProtoCanon` implementing LinuxCNC's `gcode.parse` canon callbacks:
    - `next_line(st)`: tracks `current_line = st.sequence_number`.
    - `use_length_units(units)`: records `LENGTH_UNIT_MM` (`CANON_UNITS_MM`) / `LENGTH_UNIT_IN` (`CANON_UNITS_INCHES`) and conversion factor.
    - `set_g5x_offset(...)`, `set_g92_offset(...)`, `set_xy_rotation(...)`, `tool_offset(...)`: tracks active coordinate offset (matching `rs274.interpret.StatMixin`).
    - `change_tool(pocket)` / `select_tool(tool)`: tracks active `tool_number`.
    - `straight_traverse(x, y, z, ...)`: emits `PathPrimitive(move_type=MOVE_TYPE_TRAVERSE, line=Line2D(...))`.
    - `straight_feed(x, y, z, ...)`: emits `PathPrimitive(move_type=MOVE_TYPE_FEED, line=Line2D(...))`.
    - `rigid_tap(...)` / `spindle_synced_motion` (if applicable): emits `MOVE_TYPE_THREADING`.
    - `straight_probe(...)`: emits `MOVE_TYPE_PROBE`.
    - `arc_feed(first_end, second_end, first_axis, second_axis, rotation, axis_end_point, ...)`: computes exact 2D `center`, `radius`, `start_angle_rad`, and signed `sweep_angle_rad` (handling full circles and multi-turn helical arcs cleanly) and emits `PathPrimitive(arc=Arc2D(...))`.
    - `comment(msg)` / `message(msg)`: optional non-error `ParseDiagnostic`.
  - Project `(x, y, z)` onto the requested `Plane` (`PLANE_XZ` → `(x, z)`, `PLANE_XY` → `(x, y)`, `PLANE_YZ` → `(y, z)`).
  - Track `Bounds2D` incrementally across all line endpoints and arc extrema (cardinal angles within `[start_angle, start_angle + sweep_angle]`).
  - Support `gcode_content` by writing to a `tempfile.NamedTemporaryFile(suffix=".ngc", delete=True)` before calling `gcode.parse(tmp_path, canon, unitcode, initcode)`.
  - Convert `gcode.parse` non-zero `(result, last_sequence_number)` into a `ParseDiagnostic(is_error=True, line_number=last_sequence_number, message=gcode.strerror(result))` instead of crashing.
- Wire `GCodePreviewer` into `python/backend/linuxcnc_backend.py` (reading `ini_filename` and `parameter_file` / `tool_table` from live `linuxcnc.stat()`).

### Commit 2.3: Expose `PreviewGCode` in `service.py` & Add Tests
- Implement `PreviewGCode(self, request, context)` in `python/service.py`:
  - Validate that one of `file_path` or `gcode_content` is set (`INVALID_ARGUMENT` otherwise).
  - Map `NotFoundError` → `StatusCode.NOT_FOUND`, `BackendUnavailableError` → `StatusCode.UNAVAILABLE`.
- Add unit tests:
  - `python/tests/test_gcode_previewer.py`: test `ProtoCanon` directly (no LinuxCNC required!) for `Line2D` traverse/feed, `Arc2D` CW/CCW/full-circle angles & bounds, `PLANE_XZ` vs `PLANE_XY` projection, tool changes, and diagnostics.
  - `python/tests/test_server_integration.py`: test `PreviewGCode` end-to-end over gRPC with `FakeBackend`.
- **Verification:** `bazel test //...` in `linuxcnc-grpc` + live smoke test against a LinuxCNC lathe `.ngc` file.

---

## Phase 3: `ktcnc` (Consume `Scene2D` Directly in Compose Canvas)

### Commit 3.1: Bump `linuxcnc_proto` & Add `Scene2D` Repository API
- Update `git_override` commit for `linuxcnc_proto` in `ktcnc/MODULE.bazel`.
- Add `Scene2DRepository` (in `kotlin/ro/dragossusi/data/gcode/api/Scene2DRepository.kt`):
  ```kotlin
  interface Scene2DRepository {
      suspend fun previewFile(file: Path, plane: Plane = Plane.PLANE_XZ): Scene2D
      suspend fun previewContent(gcode: String, plane: Plane = Plane.PLANE_XZ): Scene2D
  }
  ```
- Implement `Scene2DRepositoryRemote(linuxCncGrpc)` in `kotlin/ro/dragossusi/data/gcode/remote/` calling `linuxCncGrpc.previewGCode(...)`.
- Add `grpc-inprocess` unit test in `kotlin/ro/dragossusi/data/gcode/remote/test/Scene2DRepositoryRemoteTest.kt`.

### Commit 3.2: Render `Scene2D` Directly in `PathActor`
- Update `kotlin/ro/dragossusi/frontend/actor/com/mindovercnc/linuxcnc/actor/PathActor.kt` (or add `Scene2DActor.kt`):
  - Consume `ro.dragossusi.proto.linuxcnc.preview.Scene2D` directly:
    - `Line2D` → `Path.moveTo` / `Path.lineTo` (split into `feedPath`, `traversePath`, `threadingPath`).
    - `Arc2D` → `Path.arcTo(rect, startAngleDeg, sweepAngleDeg, forceMoveTo = true)` using precomputed `center`, `radius`, `startAngleRad`, `sweepAngleRad`.
    - Read `programSize`, `xPlusExtents`, `zPlusExtents` straight from `scene.bounds`.
    - Optional `activeLine: Int?` parameter to highlight the currently executing `PathPrimitive` where `primitive.lineNumber == activeLine`.
- Update `GCodeUseCase` and program/conversational preview screens to use `Scene2DRepository` (enabling live conversational preview via `previewContent(gcode)` without saving to disk!).

### Commit 3.3: Clean Up Legacy `rs274` Text Scraper (Once Local Mode Also Uses `Scene2D` or `linuxcnc-grpc`)
- Remove `parseGCodeFile` from `LinuxCncFilesService` (`kotlin/ro/dragossusi/ktcnc/rpc/LinuxCncFilesService.kt`) and `backend/server`.
- Once Local mode no longer needs the old `bin/rs274` stdout scraper, delete:
  - `kotlin/ro/dragossusi/data/gcode/local/ProcessGcodeReader.kt`
  - `kotlin/ro/dragossusi/reader/gcode/`
  - `kotlin/ro/dragossusi/frontend/domain/com/mindovercnc/linuxcnc/domain/gcode/` (`GcodeCommandParseScopeImpl` & per-command parsers)
- **Verification:** `bazel build //...` and `bazel test //...` in `ktcnc`.
