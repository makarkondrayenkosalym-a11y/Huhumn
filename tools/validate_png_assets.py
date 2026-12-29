#!/usr/bin/env python3
"""Verify every bundled Huhumn PNG is structurally complete, CRC-correct and decodable."""

from __future__ import annotations

import binascii
import struct
import sys
import zlib
from pathlib import Path

ROOT = Path(__file__).resolve().parents[1]
ASSET_ROOT = ROOT / "src/main/resources/assets/huhumn"
PNG_SIGNATURE = bytes((137, 80, 78, 71, 13, 10, 26, 10))


def validate_png(path: Path) -> None:
    raw = path.read_bytes()
    if len(raw) < 33 or raw[:8] != PNG_SIGNATURE:
        raise ValueError(f"{path.relative_to(ROOT)}: invalid PNG signature/header")

    offset = 8
    compressed = []
    saw_header = False
    saw_data = False
    saw_end = False
    width = height = 0

    while offset + 12 <= len(raw):
        length = struct.unpack(">I", raw[offset:offset + 4])[0]
        chunk_type = raw[offset + 4:offset + 8]
        end = offset + 12 + length
        if end > len(raw):
            raise ValueError(f"{path.relative_to(ROOT)}: truncated {chunk_type.decode('ascii', 'replace')} chunk")
        chunk_data = raw[offset + 8:offset + 8 + length]
        stored_crc = struct.unpack(">I", raw[offset + 8 + length:end])[0]
        actual_crc = binascii.crc32(chunk_type + chunk_data) & 0xFFFFFFFF
        if stored_crc != actual_crc:
            raise ValueError(f"{path.relative_to(ROOT)}: CRC mismatch in {chunk_type.decode('ascii', 'replace')}")

        if chunk_type == b"IHDR":
            if saw_header or length != 13:
                raise ValueError(f"{path.relative_to(ROOT)}: malformed IHDR")
            width, height = struct.unpack(">II", chunk_data[:8])
            if width <= 0 or height <= 0:
                raise ValueError(f"{path.relative_to(ROOT)}: invalid dimensions {width}x{height}")
            saw_header = True
        elif chunk_type == b"IDAT":
            if not saw_header:
                raise ValueError(f"{path.relative_to(ROOT)}: IDAT before IHDR")
            compressed.append(chunk_data)
            saw_data = True
        elif chunk_type == b"IEND":
            if length != 0:
                raise ValueError(f"{path.relative_to(ROOT)}: malformed IEND")
            saw_end = True
            offset = end
            break

        offset = end

    if not saw_header or not saw_data or not saw_end:
        raise ValueError(f"{path.relative_to(ROOT)}: missing IHDR, IDAT or IEND")
    if offset != len(raw):
        raise ValueError(f"{path.relative_to(ROOT)}: trailing bytes after IEND")
    try:
        zlib.decompress(b"".join(compressed))
    except zlib.error as error:
        raise ValueError(f"{path.relative_to(ROOT)}: invalid compressed image data: {error}") from error


def main() -> int:
    try:
        if not ASSET_ROOT.is_dir():
            raise ValueError("Missing Huhumn resource asset directory")
        files = sorted(ASSET_ROOT.rglob("*.png"))
        if not files:
            raise ValueError("No Huhumn PNG assets were found")
        for path in files:
            validate_png(path)

        for relative, expected in (
                ("textures/models/armor/gambler_hat_layer_1.png", (128, 64)),
                ("textures/item/gambler_hat.png", (16, 16)),
                ("textures/models/armor/streetwear_layer_1.png", (64, 32)),
                ("textures/item/urban_mask.png", (32, 32)),
                ("textures/item/urban_hoodie.png", (32, 32)),
                ("textures/models/armor/streetgear_layer_1.png", (64, 32)),
                ("textures/item/undercover_jacket.png", (16, 16)),
                ("textures/item/cargo_trousers.png", (16, 16)),
                ("textures/item/witness_envelope.png", (16, 16)),
                ("textures/item/burner_phone.png", (32, 32))):
            path = ASSET_ROOT / relative
            if not path.is_file():
                raise ValueError(f"Missing required clothing texture: {relative}")
            raw = path.read_bytes()
            if len(raw) < 24 or raw[:8] != PNG_SIGNATURE:
                raise ValueError(f"{relative}: invalid PNG header")
            dimensions = struct.unpack(">II", raw[16:24])
            if dimensions != expected:
                raise ValueError(
                    f"{relative}: expected {expected[0]}x{expected[1]}, got {dimensions[0]}x{dimensions[1]}")

        print(f"PNG validation OK: {len(files)} complete, CRC-correct and decodable textures; headwear, streetwear, undercover coat and gear icons have expected dimensions.")
        return 0
    except (OSError, ValueError, struct.error) as error:
        print(f"PNG validation failed: {error}", file=sys.stderr)
        return 1


if __name__ == "__main__":
    raise SystemExit(main())
