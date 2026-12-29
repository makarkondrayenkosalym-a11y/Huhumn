#!/usr/bin/env python3
"""Regression checks for the anchor-driven ambient city population system."""
from __future__ import annotations

import json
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
        raise ValueError(f"{label} missing markers: {', '.join(missing)}")


def main() -> int:
    try:
        manager = read("src/main/java/ru/huhumn/population/UrbanPopulationManager.java")
        hub = read("src/main/java/ru/huhumn/block/CityPopulationHubBlock.java")
        main_class = read("src/main/java/ru/huhumn/Huhumn.java")
        npc = read("src/main/java/ru/huhumn/entity/HumanNpcEntity.java")
        gradle = read("gradle.properties")
        ru = json.loads(read("src/main/resources/assets/huhumn/lang/ru_ru.json"))
        en = json.loads(read("src/main/resources/assets/huhumn/lang/en_us.json"))

        if "mod_version=0.76.3" not in gradle:
            raise ValueError("Population hub validation must match mod version 0.76.3")
        if "TickEvent.PlayerTickEvent" in manager or "onPlayerTick" in manager:
            raise ValueError("Player-centred spawn scanner must stay removed")
        if "getChunkAt(" in manager or "getChunk(" in manager:
            raise ValueError("Population system must never force-load chunks")

        require(manager, (
            "trySpawnFromAnchor(ServerLevel level, BlockPos anchor)",
            "ANCHOR_BLOCKS_ENABLED", "anchor_blocks_enabled",
            "SPAWN_DENSITY", 'defineInRange("spawn_density", 3, 1, 3)',
            'defineInRange("max_npcs_per_anchor", 16, 1, 32)',
            'defineInRange("attempts_per_check", 8, 1, 12)',
            'defineInRange("spawn_interval_ticks", 180, 40, 1200)',
            "getSpawnDensityMultiplier()", "Math.min(48, MAX_LOCAL_POPULATION.get() * getSpawnDensityMultiplier()",
            "+ getSpawnDensityMultiplier() * 2)",
            "Math.max(40, (SPAWN_INTERVAL_TICKS.get() / getSpawnDensityMultiplier()) * 3 / 4)",
            "getAttemptsPerCheck()", "Math.min(16, ATTEMPTS_PER_CHECK.get()",
            "+ (getSpawnDensityMultiplier() - 1) * 4)",
            "getInitialSpawnDelayTicks(BlockPos anchor)",
            "getActivationDelayTicks(BlockPos anchor)", "getMaxLocalPopulation()",
            "getGlobalSpawnCooldownTicks()", "GLOBAL_SCAN_COOLDOWN_TICKS.get()", "claimGlobalScanSlot",
            "SCAN_RETRY_JITTER_TICKS", "getScanRetryTicks(RandomSource random)",
            "random.nextInt(SCAN_RETRY_JITTER_TICKS)",
            "SpawnAttemptResult.RETRY_SOON", "getScanRetryTicks",
            "claimGlobalSpawnSlot", "isBuiltUpArea(level, candidate",
            "level.hasChunkAt", "isHiddenFromPlayers(level, candidate",
            "MIN_PLAYER_DISTANCE", "MAX_PLAYER_DISTANCE",
            "level.clip(new ClipContext(", "HitResult.Type.MISS",
            "npc.setAmbientPopulation(true)", "shouldDespawnAmbient",
        ), "Anchor-driven bounded population manager")
        require(hub, (
            "extends Block", "BooleanProperty ACTIVE",
            "public void onPlace(", "level.scheduleTick(pos, this",
            "public void tick(BlockState state, ServerLevel level",
            "UrbanPopulationManager.trySpawnFromAnchor(level, pos)",
            "UrbanPopulationManager.getInitialSpawnDelayTicks(pos)",
            "UrbanPopulationManager.getActivationDelayTicks(pos)",
            "UrbanPopulationManager.getScanRetryTicks(random)",
            "state.cycle(ACTIVE)",
            "block.huhumn.city_population_hub.enabled",
            "block.huhumn.city_population_hub.disabled",
        ), "Scheduled and toggleable district hub block")
        if "BLOCK_ENTITIES.register" in main_class or "BlockEntityTicker" in hub:
            raise ValueError("City hubs should use saved scheduled block ticks, not always-running block-entity tickers")
        require(main_class, (
            "CITY_POPULATION_HUB",
            "CityPopulationHubBlock::new",
            "CITY_POPULATION_HUB_ITEM.get()",
            "command.huhumn.natural_status",
            "UrbanPopulationManager.getSpawnDensityMultiplier()",
        ), "City population hub registration and density status")
        require(npc, (
            'tag.putBoolean("AmbientPopulation", ambientPopulation)',
            'this.ambientPopulation = tag.getBoolean("AmbientPopulation")',
            "UrbanPopulationManager.shouldDespawnAmbient(this)",
        ), "Ambient passers-by preserve their existing saved/despawn behaviour")

        blockstate = json.loads(read("src/main/resources/assets/huhumn/blockstates/city_population_hub.json"))
        if len(blockstate.get("variants", {})) != 8:
            raise ValueError("Population hub needs all facing and active/inactive blockstate variants")
        active_model = json.loads(read("src/main/resources/assets/huhumn/models/block/city_population_hub.json"))
        off_model = json.loads(read("src/main/resources/assets/huhumn/models/block/city_population_hub_off.json"))
        item_model = json.loads(read("src/main/resources/assets/huhumn/models/item/city_population_hub.json"))
        if len(active_model.get("elements", [])) < 8 or len(off_model.get("elements", [])) < 8:
            raise ValueError("Population hub model is missing its cabinet, display or status lamp")
        expected_textures = {
            "metal": "huhumn:block/city_population_hub_casing",
            "frame": "huhumn:block/city_population_hub_casing",
            "screen": "huhumn:block/city_population_hub_screen",
            "display": "huhumn:block/city_population_hub_screen",
            "button": "huhumn:block/city_population_hub_button",
        }
        for key, texture in expected_textures.items():
            if active_model["textures"].get(key) != texture or off_model["textures"].get(key) != texture:
                raise ValueError(f"Population hub model texture mismatch: {key}")
        for texture_name in (
            "city_population_hub_casing", "city_population_hub_screen",
            "city_population_hub_button", "city_population_hub_signal_on",
            "city_population_hub_signal_off",
        ):
            texture_path = ROOT / f"src/main/resources/assets/huhumn/textures/block/{texture_name}.png"
            if not texture_path.is_file():
                raise ValueError(f"Missing city population hub texture: {texture_name}")
            raw = texture_path.read_bytes()
            if len(raw) < 24 or raw[:8] != bytes((137, 80, 78, 71, 13, 10, 26, 10)):
                raise ValueError(f"Invalid city population hub PNG: {texture_name}")
            if (int.from_bytes(raw[16:20], "big"), int.from_bytes(raw[20:24], "big")) != (16, 16):
                raise ValueError(f"{texture_name} must be a vanilla-sized 16x16 texture")
        if active_model["textures"].get("signal") != "huhumn:block/city_population_hub_signal_on":
            raise ValueError("Active hub must use its green signal texture")
        if off_model["textures"].get("signal") != "huhumn:block/city_population_hub_signal_off":
            raise ValueError("Inactive hub must use its red signal texture")
        if active_model["textures"].get("signal") == off_model["textures"].get("signal"):
            raise ValueError("Active and inactive hub states must have different status lamps")
        if item_model.get("parent") != "huhumn:block/city_population_hub":
            raise ValueError("Population hub item must reuse its block model")
        recipe = json.loads(read("src/main/resources/data/huhumn/recipes/city_population_hub.json"))
        if recipe.get("result", {}).get("item") != "huhumn:city_population_hub":
            raise ValueError("Population hub crafting recipe must return the registered block")
        loot = json.loads(read("src/main/resources/data/huhumn/loot_tables/blocks/city_population_hub.json"))
        if loot["pools"][0]["entries"][0].get("name") != "huhumn:city_population_hub":
            raise ValueError("Population hub must drop itself")

        if "Math.floorMod(pos.hashCode(), 10)" in hub:
            raise ValueError("Hub retry delay must not keep a fixed per-position retry phase")

        for key in (
            "command.huhumn.natural_status",
            "block.huhumn.city_population_hub",
            "block.huhumn.city_population_hub.enabled",
            "block.huhumn.city_population_hub.disabled",
        ):
            if key not in ru or key not in en:
                raise ValueError(f"Missing RU/EN population hub translation: {key}")
        if set(ru) != set(en):
            raise ValueError("RU and EN localization keys differ")
        for locale_name, locale in (("RU", ru), ("EN", en)):
            status_line = locale["command.huhumn.natural_status"]
            if "%7$d" not in status_line or (locale_name == "EN" and "density" not in status_line.lower()):
                raise ValueError(f"{locale_name} population status must show the density multiplier")

        print(
            "Population validation OK: no player-centred scanner, saved scheduled hub ticks, "
            "loaded-chunk-only district checks, view-occluded spawn positions, density-scaled local cap/radius/rate, "
            "legacy config support, per-district/global limits, toggleable block, recipes, loot and RU/EN localization."
        )
        return 0
    except (OSError, ValueError, json.JSONDecodeError) as error:
        print(f"Population validation failed: {error}", file=sys.stderr)
        return 1


if __name__ == "__main__":
    raise SystemExit(main())
