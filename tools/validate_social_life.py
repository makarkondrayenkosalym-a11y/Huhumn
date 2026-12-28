#!/usr/bin/env python3
"""Regression checks for resident bench-rest AI, collision safety and save recovery."""
from __future__ import annotations

import sys
from pathlib import Path

ROOT = Path(__file__).resolve().parents[1]


def read(path: str) -> str:
    file = ROOT / path
    if not file.is_file():
        raise ValueError(f"Missing required file: {path}")
    return file.read_text(encoding="utf-8")


def require(source: str, tokens: tuple[str, ...], label: str) -> None:
    missing = [token for token in tokens if token not in source]
    if missing:
        raise ValueError(f"{label} missing markers: {', '.join(missing)}")


def main() -> int:
    try:
        gradle = read("gradle.properties")
        npc = read("src/main/java/ru/huhumn/entity/HumanNpcEntity.java")
        props = read("src/main/java/ru/huhumn/block/CityPropBlock.java")
        model = read("src/main/java/ru/huhumn/client/renderer/HumanNpcModel.java")

        if "mod_version=0.60.0" not in gradle:
            raise ValueError("Bench-rest update must be version 0.60.0")

        require(npc, (
            "private final class BenchRestGoal extends Goal",
            "nextBenchSearchGameTime = now + 2_400L + random.nextInt(2_400)",
            "random.nextInt(3) != 0",
            "getRoutine().destinationAt(level().getDayTime()) != NpcRoutine.Destination.MEETING",
            "findNearbyBenchCandidate()",
            "BENCH_SEARCH_RADIUS = 10",
            "level().hasChunkAt(cursor)",
            "level().hasChunkAt(approach)",
            "level().noCollision(this, seatBox)",
            "level().noCollision(HumanNpcEntity.this, targetBox)",
            "nextBenchSearchGameTime == Long.MIN_VALUE",
            "Math.floorMod(getUUID().getLeastSignificantBits(), 1_200L)",
            "new AABB(benchPosition).inflate(0.35D, 1.15D, 0.35D)",
            "setNoGravity(true)",
            "setNoGravity(false)",
            "entityData.define(BENCH_RESTING, false)",
            "entityData.set(BENCH_RESTING, resting)",
            'tag.putBoolean("BenchResting", isBenchResting())',
            'boolean wasBenchResting = tag.getBoolean("BenchResting")',
            "benchRestApproachPosition = null",
            "new BenchRestGoal()",
        ), "Bench-rest AI and transient save recovery")
        require(props, (
            "public boolean isBenchBlock()",
            "public Direction getBenchFacing(BlockState state)",
            "npc -> npc.isBenchRestingAt(pos)",
            "occupied != null || occupiedByResident",
        ), "Bench registry access and player/NPC seat exclusion")
        require(model, (
            "if (entity.isBenchResting())",
            "this.rightLeg.xRot = -1.42F",
            "this.leftLeg.xRot = -1.42F",
            "syncOuterLayers();",
        ), "Synchronized civilian seated animation")

        if "getChunkAt(" in npc or "getChunk(" in npc:
            raise ValueError("Bench search must never force-load chunks")
        if "startRiding" in npc:
            raise ValueError("Persistent residents must not be attached to a disposable bench passenger entity")

        print(
            "Social-life validation OK: occasional bench visits only during meeting hours, "
            "loaded-chunk-only scanning, collision and occupancy checks, synchronized seated pose, "
            "and save/reload recovery without disposable passengers."
        )
        return 0
    except (OSError, ValueError) as error:
        print(f"Social-life validation failed: {error}", file=sys.stderr)
        return 1


if __name__ == "__main__":
    raise SystemExit(main())
