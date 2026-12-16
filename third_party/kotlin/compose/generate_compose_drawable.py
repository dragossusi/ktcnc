#!/usr/bin/env python3
"""Generates a single Compose DrawableResource Kotlin extension property and resource JAR."""

import argparse
import os
import re
import zipfile


def to_kotlin_id(name: str) -> str:
    stem = re.sub(r"[^A-Za-z0-9_]", "_", name)
    if stem and stem[0].isdigit():
        stem = "_" + stem
    return stem


def main() -> None:
    parser = argparse.ArgumentParser()
    parser.add_argument("--package", required=True)
    parser.add_argument("--name", required=True)
    parser.add_argument("--src", required=True)
    parser.add_argument("--output-kt", required=True)
    parser.add_argument("--output-jar", required=True)
    args = parser.parse_args()

    pkg = args.package
    kt_id = to_kotlin_id(args.name)
    filename = os.path.basename(args.src)
    jar_path = f"composeResources/{pkg}/drawable/{filename}"

    with open(args.src, "rb") as f:
        data = f.read()

    os.makedirs(os.path.dirname(args.output_jar), exist_ok=True)
    with zipfile.ZipFile(args.output_jar, "w", compression=zipfile.ZIP_STORED) as zf:
        info = zipfile.ZipInfo(jar_path, date_time=(1980, 1, 1, 0, 0, 0))
        zf.writestr(info, data)

    lines = [
        f"package {pkg}",
        "",
        "import org.jetbrains.compose.resources.DrawableResource",
        "import org.jetbrains.compose.resources.InternalResourceApi",
        "import org.jetbrains.compose.resources.ResourceItem",
        "",
        "@OptIn(InternalResourceApi::class)",
        f'private val _drawable_{kt_id}: DrawableResource = DrawableResource(',
        f'    "drawable:{kt_id}",',
        f'    setOf(ResourceItem(setOf(), "{jar_path}", -1, -1)),',
        ")",
        "",
        f"public val Res.drawable.{kt_id}: DrawableResource get() = _drawable_{kt_id}",
        "",
    ]

    os.makedirs(os.path.dirname(args.output_kt), exist_ok=True)
    with open(args.output_kt, "w", encoding="utf-8") as f:
        f.write("\n".join(lines))


if __name__ == "__main__":
    main()
