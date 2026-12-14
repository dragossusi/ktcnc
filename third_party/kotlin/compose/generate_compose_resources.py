#!/usr/bin/env python3
"""Generates Compose Multiplatform Resources Kotlin accessors and resource JAR for Bazel."""

import argparse
import base64
import os
import re
import xml.etree.ElementTree as ET
import zipfile


def to_kotlin_id(name: str) -> str:
    """Convert a resource filename stem to a valid Kotlin identifier."""
    stem = re.sub(r"[^A-Za-z0-9_]", "_", name)
    if stem and stem[0].isdigit():
        stem = "_" + stem
    return stem


def main() -> None:
    parser = argparse.ArgumentParser()
    parser.add_argument("--package", required=True)
    parser.add_argument("--resource-root", required=True)
    parser.add_argument("--output-kt", required=True)
    parser.add_argument("--output-jar", required=True)
    parser.add_argument("files", nargs="*")
    args = parser.parse_args()

    pkg = args.package
    res_root = args.resource_root.rstrip("/") + "/"
    res_prefix = f"composeResources/{pkg}"

    drawables: dict[str, str] = {}  # kotlin_id -> rel_path
    fonts: dict[str, str] = {}      # kotlin_id -> rel_path
    strings: list[tuple[str, str]] = []  # (key, value)
    jar_entries: list[tuple[str, bytes]] = []

    # Sort files deterministically; prefer .xml over .png over .svg on stem collision.
    ext_priority = {".xml": 0, ".png": 1, ".jpg": 2, ".jpeg": 3, ".webp": 4, ".svg": 5}

    def sort_key(path: str):
        _, ext = os.path.splitext(path)
        return (ext_priority.get(ext.lower(), 10), path)

    for filepath in sorted(args.files, key=sort_key):
        if filepath.startswith(res_root):
            rel = filepath[len(res_root):]
        else:
            idx = filepath.find("composeResources/")
            rel = filepath[idx + len("composeResources/"):] if idx != -1 else os.path.basename(filepath)

        parts = rel.split("/", 1)
        if len(parts) != 2:
            continue
        folder, filename = parts[0], parts[1]

        if folder == "drawable" or folder.startswith("drawable-"):
            stem, _ = os.path.splitext(filename)
            kt_id = to_kotlin_id(stem)
            jar_path = f"{res_prefix}/{rel}"
            with open(filepath, "rb") as f:
                jar_entries.append((jar_path, f.read()))
            if kt_id not in drawables:
                drawables[kt_id] = jar_path
        elif folder == "font" or folder.startswith("font-"):
            stem, _ = os.path.splitext(filename)
            kt_id = to_kotlin_id(stem)
            jar_path = f"{res_prefix}/{rel}"
            with open(filepath, "rb") as f:
                jar_entries.append((jar_path, f.read()))
            if kt_id not in fonts:
                fonts[kt_id] = jar_path
        elif folder == "values" and filename.endswith(".xml"):
            tree = ET.parse(filepath)
            root = tree.getroot()
            for elem in root.findall("string"):
                name = elem.attrib.get("name")
                if name:
                    text = "".join(elem.itertext())
                    strings.append((name, text))

    # Build .cvr file for strings if any exist
    cvr_jar_path = f"{res_prefix}/values/strings.commonMain.cvr"
    string_items: list[tuple[str, int, int]] = []  # (key, offset, size)
    if strings:
        cvr_buf = bytearray(b"version:0\n")
        for key, value in strings:
            encoded = base64.b64encode(value.encode("utf-8")).decode("ascii")
            record = f"string|{key}|{encoded}".encode("utf-8")
            offset = len(cvr_buf)
            size = len(record)
            cvr_buf.extend(record)
            cvr_buf.extend(b"\n")
            string_items.append((key, offset, size))
        jar_entries.append((cvr_jar_path, bytes(cvr_buf)))

    # Write resource JAR (deterministic timestamps)
    os.makedirs(os.path.dirname(args.output_jar), exist_ok=True)
    with zipfile.ZipFile(args.output_jar, "w", compression=zipfile.ZIP_STORED) as zf:
        seen = set()
        for entry_path, data in sorted(jar_entries, key=lambda x: x[0]):
            if entry_path in seen:
                continue
            seen.add(entry_path)
            info = zipfile.ZipInfo(entry_path, date_time=(1980, 1, 1, 0, 0, 0))
            zf.writestr(info, data)

    # Generate Kotlin accessor file
    lines = [
        f"package {pkg}",
        "",
        "import org.jetbrains.compose.resources.DrawableResource",
        "import org.jetbrains.compose.resources.FontResource",
        "import org.jetbrains.compose.resources.InternalResourceApi",
        "import org.jetbrains.compose.resources.ResourceItem",
        "import org.jetbrains.compose.resources.StringResource",
        "",
        "public object Res {",
        "    public object drawable",
        "    public object font",
        "    public object string",
        "}",
        "",
    ]

    for kt_id, jar_path in sorted(drawables.items()):
        lines.extend([
            "@OptIn(InternalResourceApi::class)",
            f'private val _drawable_{kt_id}: DrawableResource = DrawableResource(',
            f'    "drawable:{kt_id}",',
            f'    setOf(ResourceItem(setOf(), "{jar_path}", -1, -1)),',
            ")",
            f"public val Res.drawable.{kt_id}: DrawableResource get() = _drawable_{kt_id}",
            "",
        ])

    for kt_id, jar_path in sorted(fonts.items()):
        lines.extend([
            "@OptIn(InternalResourceApi::class)",
            f'private val _font_{kt_id}: FontResource = FontResource(',
            f'    "font:{kt_id}",',
            f'    setOf(ResourceItem(setOf(), "{jar_path}", -1, -1)),',
            ")",
            f"public val Res.font.{kt_id}: FontResource get() = _font_{kt_id}",
            "",
        ])

    for key, offset, size in string_items:
        kt_id = to_kotlin_id(key)
        lines.extend([
            "@OptIn(InternalResourceApi::class)",
            f'private val _string_{kt_id}: StringResource = StringResource(',
            f'    "string:{key}",',
            f'    "{key}",',
            f'    setOf(ResourceItem(setOf(), "{cvr_jar_path}", {offset}L, {size}L)),',
            ")",
            f"public val Res.string.{kt_id}: StringResource get() = _string_{kt_id}",
            "",
        ])

    os.makedirs(os.path.dirname(args.output_kt), exist_ok=True)
    with open(args.output_kt, "w", encoding="utf-8") as f:
        f.write("\n".join(lines))


if __name__ == "__main__":
    main()
