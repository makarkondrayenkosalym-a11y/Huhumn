#!/usr/bin/env python3
"""Static regression checks for Huhumn's career/suspicion integration.

These checks complement (but do not replace) the Forge compile and server startup smoke test.
They intentionally use only Python's standard library.
"""
from __future__ import annotations

import json
import re
import sys
from pathlib import Path

ROOT = Path(__file__).resolve().parents[1]


def read(relative: str) -> str:
    path = ROOT / relative
    if not path.is_file():
        raise ValueError(f"Missing required file: {relative}")
    return path.read_text(encoding="utf-8")


def require(source: str, tokens: tuple[str, ...], label: str) -> None:
    missing = [token for token in tokens if token not in source]
    if missing:
        raise ValueError(f"{label} is missing required code markers: {', '.join(missing)}")


def main() -> int:
    try:
        entity = read("src/main/java/ru/huhumn/entity/HumanNpcEntity.java")
        career = read("src/main/java/ru/huhumn/career/CareerManager.java")
        board_packet = read("src/main/java/ru/huhumn/network/ContractBoardDataPacket.java")
        request_packet = read("src/main/java/ru/huhumn/network/ContractBoardRequestPacket.java")
        main_class = read("src/main/java/ru/huhumn/Huhumn.java")
        client_keys = read("src/main/java/ru/huhumn/client/HuhumnClientEvents.java")
        gradle = read("gradle.properties")
        mods_toml = read("src/main/resources/META-INF/mods.toml")

        ru = json.loads(read("src/main/resources/assets/huhumn/lang/ru_ru.json"))
        en = json.loads(read("src/main/resources/assets/huhumn/lang/en_us.json"))
        if ru.keys() != en.keys():
            raise ValueError("Russian and English translation key sets differ")

        suspicion_keys = {
            "dialogue.huhumn.suspicion_watchful",
            "dialogue.huhumn.suspicion_suspicious",
            "dialogue.huhumn.suspicion_alarmed",
        }
        missing_translations = sorted(suspicion_keys - ru.keys())
        if missing_translations:
            raise ValueError("Missing suspicion translations: " + ", ".join(missing_translations))

        require(entity, (
            "enum SuspicionStage",
            "recordSuspiciousActivity",
            "getSuspicionOf",
            "getSuspicionStage",
            "hasIdentifiedPlayerSince",
            "hasRecentSuspicionOf",
            'memoryTag.putInt("Suspicion"',
            'memoryTag.putLong("LastSuspicionUpdateTick"',
            'memoryTag.putLong("LastSuspicionEventTick"',
            'memoryTag.putLong("LastIdentifiedTick"',
            'memoryTag.putBoolean("RecognizedPlayer"',
            'memoryTag.getInt("Suspicion")',
            'memoryTag.getLong("LastIdentifiedTick")',
        ), "NPC suspicion memory")

        require(career, (
            "hasIdentifiedPlayerSince(attacker, acceptedAt)",
            "hasRecentSuspicionOf(attacker, acceptedAt, 70)",
            'data.getLong("AcceptedAt")',
            "syncBoard(player)",
        ), "Career resolution")

        require(board_packet, (
            "offer.female()",
            "offer.bodyType()",
            "offer.hairStyle()",
            "offer.outfitVariant()",
            "offer.abandoned()",
            "buffer.readBoolean()",
            "buffer.readVarInt()",
        ), "Career board packet")

        require(request_packet, (
            "REQUEST_COOLDOWN_TICKS",
            "LAST_REQUEST_BY_PLAYER",
            "context.setPacketHandled(true)",
        ), "Career board request limiter")

        ids = re.findall(
            r"NETWORK\\.messageBuilder\\([^,]+,\\s*(\\d+),",
            main_class,
        )
        if not ids:
            raise ValueError("No registered network packet IDs found")
        if len(ids) != len(set(ids)):
            raise ValueError("Duplicate network packet IDs detected")

        protocol = re.search(r'PROTOCOL_VERSION\\s*=\\s*"([^"]+)"', main_class)
        if not protocol or not protocol.group(1).strip():
            raise ValueError("Network protocol version is missing")

        career_key = re.search(r'CAREER_KEY\\s*=\\s*new KeyMapping\\([^;]*GLFW\\.GLFW_KEY_([A-Z0-9_]+)', client_keys)
        if not career_key or career_key.group(1) != "P":
            raise ValueError("Career key must remain P (vanilla Advancements uses L)")

        if "mod_version=0.22.0" not in gradle:
            raise ValueError("gradle.properties must declare mod_version=0.22.0")

        if 'modId="tacz"' in mods_toml or "mandatory=true" in mods_toml:
            raise ValueError("Optional compatibility mods must not become mandatory dependencies")

        print(
            "Career validation OK: persistent suspicion fields, contract grading, "
            f"{len(ids)} unique network IDs (protocol {protocol.group(1)}), "
            f"{len(ru)} matching RU/EN translations."
        )
        return 0
    except (OSError, ValueError, json.JSONDecodeError) as error:
        print(f"Career validation failed: {error}", file=sys.stderr)
        return 1


if __name__ == "__main__":
    raise SystemExit(main())
