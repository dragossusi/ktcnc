# Dual-Mode Architecture Plan: Local (JNI) & Remote (gRPC + kRPC)

This document tracks the multi-commit plan to support both **Local (JNI via `ktlcnc`)** and **Remote (gRPC via `linuxcnc-grpc` + kRPC via `ktcnc` backend server)** communication modes cleanly in `ktcnc`.

## Architecture Overview

```mermaid
flowchart LR
    UI["Desktop App (Compose)\n//kotlin/ro/dragossusi/frontend/app"]

    subgraph Local["Communication.Local (On-Machine)"]
        LData["data/*/local"]
        JNI["ktlcnc (JNI / NML / HAL)"]
        LDB["Local Room DB + Files + rs274"]
        LData --> JNI
        LData --> LDB
    end

    subgraph Remote["Communication.Remote (Networked)"]
        RData["data/*/remote"]
        GRPC["linuxcnc-grpc (gRPC :50051)\nStatus, Commands, Errors, HAL, INI"]
        KRPC["ktcnc Backend Server (Ktor kRPC :8080)\n//kotlin/ro/dragossusi/backend/server\nFiles, Room DB, .tbl/.var, rs274"]
        RData --> GRPC
        RData --> KRPC
    end

    UI -->|Local| Local
    UI -->|Remote| Remote
```

## Current Status Matrix

| Repository / Component | Local (JNI) | Remote (gRPC / kRPC) | Transport |
| :--- | :--- | :--- | :--- |
| `CncStatusRepository` | Done (`StatusReader`) | Partial (polls `ReadStatus`; should use `StreamStatus`) | gRPC (`linuxcnc-grpc`) |
| `CncCommandRepository` | Done (`CommandWriter`) | Done (missing `jogAbsolute`/`setBacklash`, error handling) | gRPC (`linuxcnc-grpc`) |
| `SystemMessageRepository` | Done (`ErrorReader`) | Partial (polls `ReadError`; should use `StreamErrors`) | gRPC (`linuxcnc-grpc`) |
| `HalRepository` | Done (`HalHandler`) | Partial (blocks in `init`, polls 12 pins @ 5ms) | gRPC (`linuxcnc-grpc`) |
| `IniFileRepository` | Done (local `.ini` parser) | **Stub** (returns empty/zeroes; `GetIniValue` RPC exists) | gRPC (`linuxcnc-grpc`) |
| `FileSystemRepository` | Done (Okio local FS) | Partial (hardcoded `localhost:8080`, missing `writeProgramLines`) | kRPC (`backend/server`) |
| `EditorReader` | Done (`FileEditorReader`) | **Local-only** (needs remote file read via `FileSystemService`) | kRPC (`backend/server`) |
| `LatheToolRepository` | Done (Room DB) | **Stub** (no-op) | kRPC (`backend/server`) |
| `ToolHolderRepository` | Done (Room DB) | **Stub** (no-op) | kRPC (`backend/server`) |
| `CuttingInsertsRepository` | Done (Room DB) | **Stub** (no-op) | kRPC (`backend/server`) |
| `WorkpieceMaterialRepository` | Done (Room DB) | **Stub** (no-op) | kRPC (`backend/server`) |
| `LinuxCncToolsRepository` | Done (`tool.tbl` + watcher) | **Stub** (no-op) | kRPC (`backend/server`) |
| `VarFileRepository` | Done (`.var` + watcher) | **Stub** (no-op) | kRPC (`backend/server`) |
| `GCodeInterpreterRepository` | Done (`rs274` process) | **Stub** (returns empty list) | kRPC (`backend/server`) |
| `SettingsRepository` | Done (local settings) | **Stub** (no-op) | Local or kRPC |

---

## Multi-Commit Implementation Plan

Each commit below is self-contained, builds with `bazel build //...`, and passes `bazel test //...`.

---

### Commit 1: Clean Local vs Remote DI Isolation & Startup Configuration

**Goal:** Ensure Remote mode never initializes JNI/local-only dependencies, and allow configuring remote host/ports from both CLI and UI.

**Changes:**
- **`kotlin/ro/dragossusi/frontend/app/config/Communication.kt`**
  - Expand `Communication.Remote` to carry structured endpoints:
    ```kotlin
    data class Remote(
        val host: String,
        val grpcPort: Int = 50051,
        val rpcPort: Int = 8080,
    ) : Communication
    ```
- **`kotlin/ro/dragossusi/startup/args/StartupArgs.kt` & `ArgProcessor.kt`**
  - Add `--remote <host>` (optional `--grpc-port`, `--rpc-port`) CLI arguments alongside `--legacy` (local JNI), so remote mode can be launched headless/directly without the picker window.
- **`kotlin/ro/dragossusi/frontend/app/CommunicationPickerWindow.kt` & `RemoteHostPicker.kt`**
  - Fix `focusable = false` on `CommunicationPickerWindow` (prevents keyboard input into `RemoteHostPicker`).
  - Add optional port fields (defaulting to `50051` / `8080`) in `RemoteHostPicker`.
- **`kotlin/ro/dragossusi/frontend/app/di/AppModule.kt` & `InitializerModule.kt`**
  - Move `KtLcncModule`, `ParseFactoryModule`, `databaseModule()`, and `LocalInitializerModule` so they are **only** imported in `Communication.Local` (not globally in `BaseAppModule` / `appDi`).
  - Add a `RemoteConfig` / endpoint binding so `FileSystemRepositoryRemote` (and future kRPC clients) receive the configured `host` and `rpcPort` instead of hardcoding `localhost:8080`.
  - Register a shutdown hook / lifecycle disposal for `ManagedChannel.shutdown()` and `HttpClient.close()`.

**Verification:**
- `bazel build //...`
- `bazel test //...`
- Launch app in Remote mode without `libktlcnc.so` present and verify no JNI load attempt occurs.

---

### Commit 2: Remote Startup Initializer & Connection Health Check

**Goal:** Surface connection errors cleanly in `StartupWindow` instead of crashing or hanging inside DI constructors.

**Changes:**
- **`kotlin/ro/dragossusi/frontend/app/startup/RemoteConnectionInitializer.kt`** (new)
  - Implement `Initializer` that verifies connectivity to `linuxcnc-grpc` (via `ReadStatus`) and `ktcnc-server` before entering `AppWindow`.
- **`kotlin/ro/dragossusi/data/lathehal/remote/HalRepositoryRemote.kt`**
  - Remove blocking `runBlocking { createComponent / createPin / readyComponent }` from `init {}`.
  - Expose a `suspend fun initialize()` called by a `RemoteHalInitializer` step during `StartupWindow`.
- **`kotlin/ro/dragossusi/frontend/app/di/InitializerModule.kt`**
  - Branch startup steps cleanly:
    - **Local:** `AppDirInitializer` → `KtlCncInitializer` → `databaseInitializer` → `StatusWatchInitializer`
    - **Remote:** `AppDirInitializer` → `RemoteConnectionInitializer` → `RemoteHalInitializer` → `StatusWatchInitializer`

**Verification:**
- `bazel build //...`
- Add unit tests for `RemoteConnectionInitializer` and `HalRepositoryRemote.initialize()` using `grpc-inprocess`.

---

### Commit 3: gRPC Streaming for Status & Errors (`StreamStatus` / `StreamErrors`)

**Goal:** Replace 100ms unary polling loops with server-streaming gRPC RPCs already defined in `linuxcnc.proto`, with reconnect backoff.

**Changes:**
- **`kotlin/ro/dragossusi/data/linuxcnc/remote/CncStatusRepositoryRemote.kt`**
  - Use `linuxCncGrpc.streamStatus(StreamStatusRequest.newBuilder().setIntervalMs(100).build())`.
  - Wrap collection in a retry loop with exponential backoff (e.g., 500ms → 5s) on `StatusException` / transport errors.
- **`kotlin/ro/dragossusi/data/linuxcnc/remote/SystemMessageRepositoryRemote.kt`**
  - Use `linuxCncGrpc.streamErrors(StreamErrorsRequest.getDefaultInstance())` with the same reconnect/backoff helper.
- **`kotlin/ro/dragossusi/data/linuxcnc/remote/CncCommandRepositoryRemote.kt`**
  - Catch and log `StatusException` consistently instead of crashing the UI thread on transient disconnects.
  - Ensure `executeMdiCommand` returns `false` on gRPC error.
- **Tests:**
  - Add `//kotlin/ro/dragossusi/data/linuxcnc/remote:remote_test` (`kt_jvm_test`) using `io.grpc.inprocess.InProcessServerBuilder` and a fake `LinuxCncGrpcKt.LinuxCncCoroutineImplBase`.

**Verification:**
- `bazel test //kotlin/ro/dragossusi/data/linuxcnc/remote:all`

---

### Commit 4: Implement `IniFileRepositoryRemote` via `GetIniValue` gRPC

**Goal:** Replace the stub `IniFileRepositoryRemote` with real machine configuration and axis limits fetched from `linuxcnc-grpc`.

**Changes:**
- **`kotlin/ro/dragossusi/data/linuxcnc/remote/IniFileRepositoryRemote.kt`**
  - Query `linuxCncGrpc.getIniValue(GetIniValueRequest)` for:
    - `[DISPLAY] PROGRAM_PREFIX`
    - `[RS274NGC] PARAMETER_FILE`
    - `[EMCIO] TOOL_TABLE`
    - `[JOINT_0]` & `[JOINT_1]` (`MIN_LIMIT`, `MAX_LIMIT`, `HOME`, `HOME_OFFSET`)
  - Cache the loaded `IniFile` (loaded during startup or lazily) and implement `getActiveLimits()`, `setCustomG53AxisLimits()`, `toggleCustomLimits()`, and `isCustomLimitsActive()` matching `IniFileRepositoryLocal`.
- **Tests:**
  - Add `IniFileRepositoryRemoteTest` verifying INI parsing and custom G53 limits toggling against a fake gRPC server.

**Verification:**
- `bazel test //kotlin/ro/dragossusi/data/linuxcnc/remote:all`

---

### Commit 5: Complete Remote FileSystem & Remote `EditorReader` (`backend/server` + `ktcnc/rpc`)

**Goal:** Make G-code program browsing, viewing, and saving work end-to-end in Remote mode.

**Changes:**
- **`kotlin/ro/dragossusi/ktcnc/rpc/FileSystemService.kt`**
  - Add:
    - `suspend fun readFileLines(path: String): List<String>`
    - `suspend fun writeProgramLines(lines: List<String>, programName: String)`
- **`kotlin/ro/dragossusi/backend/server/service/FileSystemServiceImpl.kt` & `Routing.kt`**
  - Configure root directory from CLI/env/INI `PROGRAM_PREFIX` instead of hardcoded `"/"`.
  - Implement `readFileLines` and `writeProgramLines` with path-traversal protection (restricting access to `root`).
- **`kotlin/ro/dragossusi/data/linuxcnc/remote/FileSystemRepositoryRemote.kt`**
  - Inject remote host & RPC port (no more hardcoded `localhost:8080`).
  - Reuse a single `FileSystemService` client instance instead of opening a new WebSocket/RPC session per call.
  - Implement `writeProgramLines`.
- **`kotlin/ro/dragossusi/editor/` & `AppModule.kt`**
  - Add `RemoteEditorReader(fileSystemRepository)` (or `FileSystemService`) and bind it as `EditorReader` in `Communication.Remote`, keeping `FileEditorReader` for `Communication.Local`.

**Verification:**
- `bazel build //...`
- Add kRPC client/server test for `FileSystemService`.

---

### Commit 6: Remote Tools & Materials DB via kRPC (`data/lathetools/remote` + `backend/server`)

**Goal:** Serve the Room database (`LatheTool`, `ToolHolder`, `CuttingInsert`, `WorkpieceMaterial`, `FeedsAndSpeeds`) from `backend/server` so Remote clients share the machine's tool library.

**Changes:**
- **`kotlin/ro/dragossusi/ktcnc/rpc/`**
  - Add `@Serializable` DTOs (or annotate domain models if appropriate) and `@Rpc` service interfaces:
    - `LatheToolService`
    - `ToolHolderService`
    - `CuttingInsertsService`
    - `WorkpieceMaterialService`
- **`kotlin/ro/dragossusi/backend/server/`**
  - Initialize `KtcncDatabase` (reusing `//kotlin/ro/dragossusi/backend/database` and `//kotlin/ro/dragossusi/data/lathetools/local`) inside `KtcncServer`.
  - Register the 4 tool/material kRPC services in `Routing.kt`.
- **`kotlin/ro/dragossusi/data/lathetools/remote/`**
  - Implement `LatheToolRepositoryRemote`, `ToolHolderRepositoryRemote`, `CuttingInsertsRepositoryRemote`, and `WorkpieceMaterialRepositoryRemote` using the kRPC services.
  - Wire them in `ToolsRemoteModule`.

**Verification:**
- `bazel build //...`
- Unit/integration test for tool CRUD round-trip over kRPC.

---

### Commit 7: Remote LinuxCNC Tool Table, Var File & G-Code Interpreter

**Goal:** Complete the remaining 3 stubbed remote repositories that require access to LinuxCNC host files/binaries (`tool.tbl`, `.var`, `rs274`).

**Changes:**
- **`kotlin/ro/dragossusi/ktcnc/rpc/` & `kotlin/ro/dragossusi/backend/server/`**
  - Add `LinuxCncToolsService` (delegating to `LinuxCncToolsRepositoryLocal` on the server + triggering `LoadToolTable` on LinuxCNC).
  - Add `VarFileService` (streaming `ParametersState` from `VarFileRepositoryLocal` on the server).
  - Add `GCodeInterpreterService` (running `ProcessGcodeReader` / `rs274` on the server and returning `List<GCodeCommand>`).
- **`kotlin/ro/dragossusi/data/linuxcnc/remote/`**
  - Implement `LinuxCncToolsRepositoryRemote` and `VarFileRepositoryRemote`.
- **`kotlin/ro/dragossusi/data/gcode/remote/`**
  - Implement `GCodeInterpreterRepositoryRemote`.

**Verification:**
- `bazel build //...`
- `bazel test //...`

---

### Commit 8: Remote Settings Strategy & HAL Polling Optimization

**Goal:** Finalize `SettingsRepository` behavior in Remote mode and reduce network overhead in `HalRepositoryRemote`.

**Changes:**
- **Settings (`kotlin/ro/dragossusi/data/settings/remote/`):**
  - Decide whether settings live on the machine (add `SettingsService` to `backend/server`) or per-client (reuse `SettingsRepositoryLocal` in `remoteDataModule` and delete `data/settings/remote`).
  - Implement the chosen approach so settings persist instead of returning hardcoded defaults.
- **HAL (`kotlin/ro/dragossusi/data/lathehal/remote/HalRepositoryRemote.kt`):**
  - Currently polls 12 pins independently every 5ms (~2,400 unary RPCs/sec).
  - Short-term: consolidate into a single polling loop (or configurable refresh interval, e.g., 20–50ms) and share a single `SharedFlow` snapshot across all pin flows.
  - Long-term (requires `linuxcnc-proto` update): add `StreamPinValues(repeated string pin_names)` to `linuxcnc.proto` and `linuxcnc-grpc`.

**Verification:**
- `bazel build //...`
- `bazel test //...`

---

### Commit 9: End-to-End Integration & Documentation

**Goal:** Verify both Local (JNI) and Remote (gRPC + kRPC) modes end-to-end and document how to run both.

**Changes:**
- Update `README.md` with instructions for:
  - **Local mode:** running `bazel run //kotlin/ro/dragossusi/frontend/app -- --legacy <path/to/lathe.ini>` alongside LinuxCNC.
  - **Remote mode:** running `linuxcnc-grpc` (`:50051`) + `bazel run //kotlin/ro/dragossusi/backend/server` (`:8080`) on the LinuxCNC host, and `bazel run //kotlin/ro/dragossusi/frontend/app -- --remote <host>` on the client.
- Verify manually against a LinuxCNC sim config:
  - [ ] Local mode: startup, status updates, homing, jogging, MDI, tool table, G-code preview, program run.
  - [ ] Remote mode: startup via picker and via `--remote`, status streaming, error streaming, INI limits, file browser, editor view/save, tool DB CRUD, G-code preview, MDI & jog commands.
