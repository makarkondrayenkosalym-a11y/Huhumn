#!/usr/bin/env python3
"""Validate Huhumn translation files and the complete dynamic NPC dialogue matrix."""

import json
import sys
from pathlib import Path

ROOT = Path(__file__).resolve().parents[1]
LANG_DIR = ROOT / "src/main/resources/assets/huhumn/lang"
LANGUAGES = ("en_us", "ru_ru")
PERSONALITIES = ("calm", "friendly", "nervous", "bold", "lazy", "curious")

REQUIRED_KEYS = {
    "entity.huhumn.human_npc",
    "item.huhumn.human_npc_spawn_egg",
    "key.categories.huhumn",
    "key.huhumn.talk",
    "key.huhumn.provoke",
    "key.huhumn.rob",
    "key.huhumn.follow",
    "hud.huhumn.talk",
    "hud.huhumn.provoke",
    "hud.huhumn.rob",
    "hud.huhumn.follow",
    "interaction.huhumn.follow_started",
    "interaction.huhumn.follow_stopped",
    "interaction.huhumn.follow_declined",
    "interaction.huhumn.follow_busy",
    "interaction.huhumn.provoke",
    "interaction.huhumn.rob_success",
    "interaction.huhumn.rob_fail",
    "interaction.huhumn.rob_cooldown",
    "dialogue.huhumn.fear_armed",
    "dialogue.huhumn.fear_memory",
    "dialogue.huhumn.distrust",
    "dialogue.huhumn.murder_witness",
    "dialogue.huhumn.witnessed_assault",
    "dialogue.huhumn.witnessed_robbery",
    "dialogue.huhumn.witnessed_threat",
    "dialogue.huhumn.heard_assault",
    "dialogue.huhumn.heard_robbery",
    "dialogue.huhumn.heard_threat",
    "dialogue.huhumn.heard_murder",
    "dialogue.huhumn.grief",
    "event.huhumn.death_grief",
    "event.huhumn.death_accuse",
    "event.huhumn.death_panic",
    "event.huhumn.death_shock",
    "event.huhumn.crime_callout",
    "event.huhumn.crime_panic",
    "event.huhumn.crime_shock",
    "event.huhumn.police_dispatched",
    "event.huhumn.police_investigating",
    "event.huhumn.police_ordered_stop",
    "event.huhumn.police_arrested_you",
    "event.huhumn.police_arrested",
    "event.huhumn.gunfire_panic",
    "event.huhumn.gunfire_warning",
    "event.huhumn.gunfire_shock",
    "crime.huhumn.assault",
    "crime.huhumn.robbery",
    "crime.huhumn.threat",
    "crime.huhumn.murder",
    "crime.huhumn.incident",
    "command.huhumn.police_enabled",
    "command.huhumn.police_disabled",
    "command.huhumn.police_status",
    "command.huhumn.police_spawned",
    "command.huhumn.police_cleared",
    "command.huhumn.enabled",
    "command.huhumn.disabled",
    "command.huhumn.natural_status",
    "dialogue.huhumn.police_officer",
    "dialogue.huhumn.suspicion_watchful",
    "dialogue.huhumn.suspicion_suspicious",
    "dialogue.huhumn.suspicion_alarmed",
    "gui.huhumn.contracts.cancel",
    "gui.huhumn.contracts.active_header",
    "gui.huhumn.contracts.active_hint",
    "gui.huhumn.contracts.active_cancel_hint",
    "gui.huhumn.contracts.profile",
    "gui.huhumn.contracts.dossier",
    "gui.huhumn.contracts.accept",
    "gui.huhumn.contracts.records",
    "gui.huhumn.dossier.title",
    "gui.huhumn.dossier.subtitle",
    "gui.huhumn.dossier.distance",
    "gui.huhumn.dossier.gender",
    "gui.huhumn.dossier.build",
    "gui.huhumn.dossier.hair",
    "gui.huhumn.dossier.clothing",
    "gui.huhumn.dossier.temperament",
    "gui.huhumn.dossier.behaviour",
    "gui.huhumn.dossier.note",
    "gui.huhumn.dossier.bonus_short",
    "gui.huhumn.dossier.back",
    "gui.huhumn.dossier.accept",
    "career.huhumn.no_active",
    "career.huhumn.abandoned",
    "career.huhumn.gender.female",
    "career.huhumn.gender.male",
    "career.huhumn.body.slim",
    "career.huhumn.body.average",
    "career.huhumn.body.full",
    "career.huhumn.body.athletic",
    "career.huhumn.body.muscular",
    "career.huhumn.hair.short",
    "career.huhumn.hair.left_fringe",
    "career.huhumn.hair.right_fringe",
    "career.huhumn.hair.long",
    "career.huhumn.hair.close_crop",
    "career.huhumn.hair.center_fringe",
    "career.huhumn.hair.heavy_fringe",
    "career.huhumn.hair.parted",
    "career.huhumn.hair.long_sides",
    "career.huhumn.hair.shoulder_length",
    "career.huhumn.hair.top_part",
    "career.huhumn.hair.long_fringe",
    "career.huhumn.hair.ponytail",
    "career.huhumn.hair.bun",
    "career.huhumn.hair.curly",
    "career.huhumn.hair.braids",
    "career.huhumn.hair.bob",
    "career.huhumn.hair.textured_crop",
    "career.huhumn.outfit.casual_shirt",
    "career.huhumn.outfit.zip_jacket",
    "career.huhumn.outfit.hoodie",
    "career.huhumn.outfit.work_vest",
    "career.huhumn.outfit.coat",
    "career.huhumn.outfit.striped_sweater",
    "career.huhumn.outfit.polo",
    "career.huhumn.outfit.overshirt",
    "career.huhumn.outfit.blouse",
    "career.huhumn.outfit.formal_jacket",
    "career.huhumn.outfit.utility_jacket",
    "career.huhumn.outfit.scarf",
    "career.huhumn.outfit.cardigan",
    "career.huhumn.outfit.sports_top",
    "career.huhumn.outfit.apron",
    "career.huhumn.outfit.graphic_tee",
    "career.huhumn.outfit.denim_jacket",
    "career.huhumn.outfit.bomber_jacket",
    "career.huhumn.outfit.flannel_shirt",
    "career.huhumn.outfit.varsity_jacket",
    "career.huhumn.outfit.raincoat",
    "career.huhumn.outfit.puffer_jacket",
    "career.huhumn.outfit.mechanic_overalls",
    "career.huhumn.outfit.reflective_vest",
    "career.huhumn.outfit.sweatshirt",
    "career.huhumn.outfit.turtleneck",
    "career.huhumn.outfit.plaid_shirt",
    "career.huhumn.outfit.trench_coat",
    "career.huhumn.outfit.windbreaker",
    "career.huhumn.outfit.rugby_shirt",
    "career.huhumn.outfit.delivery_uniform",
    "career.huhumn.outfit.layered_hoodie",
    "career.huhumn.personality.description.calm",
    "career.huhumn.personality.description.friendly",
    "career.huhumn.personality.description.nervous",
    "career.huhumn.personality.description.bold",
    "career.huhumn.personality.description.lazy",
    "career.huhumn.personality.description.curious",
    "key.huhumn.career",
    "gui.huhumn.contracts.title",
    "gui.huhumn.contracts.subtitle",
    "gui.huhumn.contracts.stats",
    "gui.huhumn.contracts.active",
    "gui.huhumn.contracts.loading",
    "gui.huhumn.contracts.empty",
    "gui.huhumn.contracts.empty_hint",
    "gui.huhumn.contracts.details",
    "gui.huhumn.contracts.reward",
    "gui.huhumn.contracts.records",
    "gui.huhumn.contracts.refresh",
    "gui.huhumn.contracts.close",
    "career.huhumn.already_active",
    "career.huhumn.target_unavailable",
    "career.huhumn.accepted",
    "career.huhumn.failed",
    "career.huhumn.completed.ghost",
    "career.huhumn.completed.clean",
    "career.huhumn.completed.exposed",
    "career.huhumn.personality.calm",
    "career.huhumn.personality.friendly",
    "career.huhumn.personality.nervous",
    "career.huhumn.personality.bold",
    "career.huhumn.personality.lazy",
    "career.huhumn.personality.curious",
}

REQUIRED_KEYS.update({
    "gui.huhumn.dossier.routine",
    "gui.huhumn.dossier.hours",
    "gui.huhumn.dossier.routine_bonus",
    "gui.huhumn.dossier.stakeout_note",
    "gui.huhumn.dossier.stakeout_bonus",
    "career.huhumn.routine.early_bird",
    "career.huhumn.routine.day_worker",
    "career.huhumn.routine.late_starter",
    "career.huhumn.routine.night_owl",
    "career.huhumn.routine.wanderer",
    "career.huhumn.routine.homebound",
    "career.huhumn.routine.hours.early_bird",
    "career.huhumn.routine.hours.day_worker",
    "career.huhumn.routine.hours.late_starter",
    "career.huhumn.routine.hours.night_owl",
    "career.huhumn.routine.hours.wanderer",
    "career.huhumn.routine.hours.homebound",
    "career.huhumn.routine_bonus",
})
REQUIRED_KEYS.update({
    "item.huhumn.tactical_helmet",
    "item.huhumn.ballistic_vest",
    "item.huhumn.field_trousers",
    "item.huhumn.combat_boots",
    "item.huhumn.first_aid_kit",
    "item.huhumn.first_aid_kit.tooltip",
    "item.huhumn.first_aid_kit.used",
    "item.huhumn.adrenaline_injector",
    "item.huhumn.adrenaline_injector.tooltip",
    "item.huhumn.adrenaline_injector.used",
    "item.huhumn.adrenaline_injector.aftereffect",
    "item.huhumn.spyglass",
    "gui.huhumn.contracts.armory",
    "gui.huhumn.contracts.cancel_short",
    "gui.huhumn.contracts.rank",
    "gui.huhumn.contracts.briefing_title",
    "gui.huhumn.contracts.briefing",
    "gui.huhumn.gear.title",
    "gui.huhumn.gear.subtitle",
    "gui.huhumn.gear.balance",
    "gui.huhumn.gear.rank",
    "gui.huhumn.gear.buy",
    "gui.huhumn.gear.back",
    "gui.huhumn.gear.price",
    "gui.huhumn.gear.unlock",
    "gui.huhumn.gear.description.tactical_helmet",
    "gui.huhumn.gear.description.city_cap",
    "gui.huhumn.gear.description.cigarette",
    "gui.huhumn.gear.description.ballistic_vest",
    "gui.huhumn.gear.description.field_trousers",
    "gui.huhumn.gear.description.combat_boots",
    "gui.huhumn.gear.description.first_aid_kit",
    "gui.huhumn.gear.description.adrenaline_injector",
    "gui.huhumn.gear.description.spyglass",
    "gui.huhumn.gear.scroll_hint",
    "gui.huhumn.gear.low_credits",
    "career.huhumn.rank.recruit",
    "career.huhumn.rank.runner",
    "career.huhumn.rank.contractor",
    "career.huhumn.rank.operator",
    "career.huhumn.rank.specialist",
    "career.huhumn.rank.phantom",
    "career.huhumn.rank.legend",
    "career.huhumn.shop.bought",
    "career.huhumn.shop.not_enough",
    "career.huhumn.shop.locked",
    "career.huhumn.shop.full",
    "career.huhumn.shop.unknown",
})

REQUIRED_KEYS.update({
    "item.huhumn.cigarette",
    "item.huhumn.cigarette.tooltip",
    "item.huhumn.cigarette.finished",
    "interaction.huhumn.rob_reward_cash",
    "interaction.huhumn.rob_reward_item",
    "gui.huhumn.gear.supplies",
    "gui.huhumn.supplies.title",
    "gui.huhumn.supplies.subtitle",
    "gui.huhumn.supplies.buy",
    "gui.huhumn.supplies.back",
    "gui.huhumn.supplies.description",
    "gui.huhumn.supplies.pack_size",
    "gui.huhumn.supplies.price",
    "gui.huhumn.supplies.ready",
    "gui.huhumn.supplies.cigarette_desc",
    "gui.huhumn.supplies.coffee_desc",
    "gui.huhumn.supplies.newspaper_desc",
    "item.huhumn.coffee",
    "item.huhumn.coffee.tooltip",
    "item.huhumn.coffee.finished",
    "item.huhumn.paper_cup",
    "item.huhumn.paper_cup.tooltip",
    "item.huhumn.newspaper",
    "item.huhumn.newspaper.tooltip",
    "item.huhumn.newspaper.edition",
    "career.huhumn.outfit.knit_sweater","career.huhumn.outfit.leather_jacket","career.huhumn.outfit.business_suit",
    "career.huhumn.outfit.denim_shirt","career.huhumn.outfit.winter_parka","career.huhumn.outfit.cafe_apron",
    "career.huhumn.outfit.postal_uniform","career.huhumn.outfit.tracksuit","career.huhumn.outfit.poncho",
    "career.huhumn.outfit.quilted_vest","career.huhumn.outfit.security_uniform","career.huhumn.outfit.medical_scrubs",
    "career.huhumn.outfit.hiking_vest","career.huhumn.outfit.work_shirt","career.huhumn.outfit.long_cardigan",
    "career.huhumn.outfit.polo_jacket",
    "career.huhumn.outfit.wool_overcoat",
    "career.huhumn.outfit.fleece_jacket",
    "career.huhumn.outfit.quarter_zip",
    "career.huhumn.outfit.graphic_sweatshirt",
    "career.huhumn.outfit.commuter_shell",
    "career.huhumn.outfit.carpenter_overshirt",
    "career.huhumn.outfit.quilted_bomber",
    "career.huhumn.outfit.smart_blazer",
    "block.huhumn.city_bench","block.huhumn.city_trash_bin","block.huhumn.city_street_lamp",
    "block.huhumn.city_bus_stop_sign","block.huhumn.city_traffic_cone","block.huhumn.city_mailbox","block.huhumn.paper_cup",
    "block.huhumn.city_trash_bin.hint","city.huhumn.recycle.success","city.huhumn.recycle.limit",
    "city.huhumn.bus_stop.day","city.huhumn.bus_stop.night",
    "city.huhumn.mailbox.delivered","city.huhumn.mailbox.already_claimed",
    "city.huhumn.mailbox.inventory_full","city.huhumn.mailbox.empty_hand",
})

REQUIRED_KEYS.update({
    "gui.huhumn.dossier.occupation",
    "career.huhumn.occupation.resident",
    "career.huhumn.occupation.construction_worker",
    "career.huhumn.occupation.office_worker",
    "career.huhumn.occupation.mechanic",
    "career.huhumn.occupation.athlete",
    "career.huhumn.occupation.cafe_worker",
    "career.huhumn.occupation.courier",
    "career.huhumn.occupation.postal_worker",
    "career.huhumn.occupation.security_guard",
    "career.huhumn.occupation.medical_worker",
    "career.huhumn.occupation.park_ranger",
    "item.huhumn.city_cap",
    "itemGroup.huhumn.items",
    "interaction.huhumn.bench_occupied",
})

for family in ("armed", "trust", "first", "repeat"):
    REQUIRED_KEYS.update(
        f"dialogue.huhumn.{family}.{personality}"
        for personality in PERSONALITIES
    )


REQUIRED_KEYS.update({
    "career.huhumn.perk.recruit",
    "career.huhumn.perk.runner",
    "career.huhumn.perk.contractor",
    "career.huhumn.perk.operator",
    "career.huhumn.perk.specialist",
    "career.huhumn.perk.phantom",
    "career.huhumn.perk.legend",
    "career.huhumn.perk_reward",
    "dialogue.huhumn.npc_surrender",
    "event.huhumn.npc_surrender",
})


REQUIRED_KEYS.update({
    "career.huhumn.stakeout.complete",
    "career.huhumn.stakeout.reward",
    "gui.huhumn.contracts.stakeout_progress",
    "gui.huhumn.contracts.stakeout_ready",
})


REQUIRED_KEYS.update({
    "career.huhumn.outfit.urban_biker",
    "career.huhumn.outfit.urban_corduroy",
    "career.huhumn.outfit.urban_winter_parka",
    "career.huhumn.outfit.urban_waistcoat",
    "block.huhumn.city_fire_hydrant",
    "block.huhumn.city_parking_meter",
    "city.huhumn.fire_hydrant.info",
    "city.huhumn.parking_meter.info",
})

REQUIRED_KEYS.update({
    "item.huhumn.undercover_jacket",
    "item.huhumn.cargo_trousers",
    "item.huhumn.witness_envelope",
    "item.huhumn.witness_envelope.tooltip",
    "item.huhumn.burner_phone",
    "item.huhumn.burner_phone.tooltip",
    "gui.huhumn.gear.description.burner_phone",
    "gui.huhumn.gear.description.undercover_jacket",
    "gui.huhumn.gear.description.cargo_trousers",
    "gui.huhumn.gear.description.witness_envelope",
    "interaction.huhumn.witness_envelope_accepted",
    "interaction.huhumn.witness_envelope_refused",
})

REQUIRED_KEYS.update({
    "career.huhumn.tier.street",
    "career.huhumn.tier.professional",
    "career.huhumn.tier.elite",
    "career.huhumn.tier.black",
    "career.huhumn.challenge.stakeout",
    "career.huhumn.challenge.routine",
    "career.huhumn.challenge.ghost",
    "career.huhumn.challenge.none",
    "career.huhumn.challenge.completed",
    "career.huhumn.challenge.missed",
    "gui.huhumn.contracts.offer_meta",
    "gui.huhumn.contracts.active_meta",
    "gui.huhumn.dossier.contract_tier",
    "gui.huhumn.dossier.challenge",
})

REQUIRED_KEYS.update({
    "career.huhumn.activity.quiet",
    "career.huhumn.activity.steady",
    "career.huhumn.activity.busy",
    "career.huhumn.complication.standard",
    "career.huhumn.complication.crowded",
    "career.huhumn.complication.watchful",
    "career.huhumn.complication.patrol",
    "gui.huhumn.contracts.offer_environment",
    "gui.huhumn.contracts.active_meta",
    "gui.huhumn.dossier.environment",
})


def load_language(language: str) -> dict[str, str]:
    path = LANG_DIR / f"{language}.json"
    try:
        with path.open("r", encoding="utf-8") as file:
            data = json.load(file)
    except FileNotFoundError:
        raise ValueError(f"Missing language file: {path.relative_to(ROOT)}")
    except json.JSONDecodeError as error:
        raise ValueError(
            f"Invalid JSON in {path.relative_to(ROOT)}: "
            f"line {error.lineno}, column {error.colno}: {error.msg}"
        ) from error

    if not isinstance(data, dict):
        raise ValueError(f"{path.name} must contain a JSON object")

    invalid = [key for key, value in data.items()
               if not isinstance(key, str) or not isinstance(value, str) or not value.strip()]
    if invalid:
        raise ValueError(f"{path.name} has empty or non-string entries: {invalid}")

    missing = sorted(REQUIRED_KEYS - data.keys())
    extra = sorted(data.keys() - REQUIRED_KEYS)
    if missing or extra:
        details = []
        if missing:
            details.append(f"missing: {', '.join(missing)}")
        if extra:
            details.append(f"unexpected: {', '.join(extra)}")
        raise ValueError(f"{path.name}: " + "; ".join(details))

    return data


def main() -> int:
    try:
        spawn_egg_model = ROOT / "src/main/resources/assets/huhumn/models/item/human_npc_spawn_egg.json"
        if not spawn_egg_model.is_file():
            raise ValueError("Missing spawn egg item model: " + str(spawn_egg_model.relative_to(ROOT)))
        try:
            with spawn_egg_model.open("r", encoding="utf-8") as file:
                model = json.load(file)
        except json.JSONDecodeError as error:
            raise ValueError(f"Invalid spawn egg model JSON: line {error.lineno}, column {error.colno}") from error
        if model.get("parent") != "item/template_spawn_egg":
            raise ValueError("Spawn egg item model must inherit item/template_spawn_egg")

        for item_id in ("tactical_helmet", "ballistic_vest", "field_trousers", "combat_boots", "city_cap", "urban_mask", "urban_hoodie", "burner_phone", "cigarette", "coffee", "paper_cup", "newspaper", "first_aid_kit", "adrenaline_injector"):
            model_path = ROOT / f"src/main/resources/assets/huhumn/models/item/{item_id}.json"
            if not model_path.is_file():
                raise ValueError(f"Missing item model: {item_id}")
            try:
                with model_path.open("r", encoding="utf-8") as file:
                    item_model = json.load(file)
            except json.JSONDecodeError as error:
                raise ValueError(f"Invalid item model JSON for {item_id}: line {error.lineno}") from error
            expected_parent = "minecraft:item/generated"
            if item_id == "cigarette":
                expected_parent = "minecraft:block/block"
                if not item_model.get("elements") or "cigarette" not in item_model.get("textures", {}):
                    raise ValueError("Cigarette must use a real cuboid item model")
            elif item_id == "paper_cup":
                expected_parent = "huhumn:block/paper_cup"
            if item_model.get("parent") != expected_parent:
                raise ValueError(f"{item_id} has an unexpected item model parent")
            if item_id in ("cigarette", "paper_cup"):
                continue
            if item_model.get("textures", {}).get("layer0") != f"huhumn:item/{item_id}":
                raise ValueError(f"{item_id} item model must point to its own icon texture")
            icon_path = ROOT / f"src/main/resources/assets/huhumn/textures/item/{item_id}.png"
            if not icon_path.is_file():
                raise ValueError(f"Missing item icon texture: {item_id}")
            icon_png = icon_path.read_bytes()
            if len(icon_png) < 24 or icon_png[:8] != bytes((137, 80, 78, 71, 13, 10, 26, 10)):
                raise ValueError(f"Invalid item icon PNG: {item_id}")
            if (int.from_bytes(icon_png[16:20], "big"), int.from_bytes(icon_png[20:24], "big")) != (32, 32):
                raise ValueError(f"{item_id} item icon must be 32x32")

        for armor_layer in ("tactical_layer_1.png", "tactical_layer_2.png", "city_cap_layer_1.png", "streetwear_layer_1.png"):
            armor_path = ROOT / "src/main/resources/assets/huhumn/textures/models/armor" / armor_layer
            if not armor_path.is_file():
                raise ValueError(f"Missing tactical armor UV texture: {armor_layer}")
            raw = armor_path.read_bytes()
            if len(raw) < 24 or raw[:8] != bytes((137, 80, 78, 71, 13, 10, 26, 10)):
                raise ValueError(f"Invalid PNG armor texture: {armor_layer}")
            width = int.from_bytes(raw[16:20], "big")
            height = int.from_bytes(raw[20:24], "big")
            if (width, height) != (64, 32):
                raise ValueError(f"{armor_layer} must be 64x32, found {width}x{height}")

        block_ids = ("city_bench","city_trash_bin","city_street_lamp","city_bus_stop_sign","city_traffic_cone","city_mailbox","city_fire_hydrant","city_parking_meter","city_population_hub")
        facings = {"facing=north","facing=east","facing=south","facing=west"}
        for block_id in block_ids:
            state_path = ROOT / f"src/main/resources/assets/huhumn/blockstates/{block_id}.json"
            model_path = ROOT / f"src/main/resources/assets/huhumn/models/block/{block_id}.json"
            item_path = ROOT / f"src/main/resources/assets/huhumn/models/item/{block_id}.json"
            loot_path = ROOT / f"src/main/resources/data/huhumn/loot_tables/blocks/{block_id}.json"
            recipe_path = ROOT / f"src/main/resources/data/huhumn/recipes/{block_id}.json"
            for required_path in (state_path,model_path,item_path,loot_path,recipe_path):
                if not required_path.is_file():
                    raise ValueError(f"Missing city prop resource: {required_path.relative_to(ROOT)}")
            with state_path.open("r",encoding="utf-8") as file:
                state=json.load(file)
            variants = set(state.get("variants", {}))
            if block_id == "city_bench":
                expected_variants = {
                    f"facing={facing},left={left},right={right}"
                    for facing in ("north", "east", "south", "west")
                    for left in ("true", "false")
                    for right in ("true", "false")
                }
                if variants != expected_variants:
                    raise ValueError("city_bench must define all 16 facing/connection states")
                for variant in state["variants"].values():
                    variant_model = ROOT / "src/main/resources/assets/huhumn/models" / (variant["model"].split(":", 1)[1] + ".json")
                    if not variant_model.is_file():
                        raise ValueError(f"Missing connected bench model: {variant_model.relative_to(ROOT)}")
            elif block_id == "city_population_hub":
                expected_variants = {
                    f"active={active},facing={facing}"
                    for active in ("true", "false")
                    for facing in ("north", "east", "south", "west")
                }
                if variants != expected_variants:
                    raise ValueError("city_population_hub must define all eight active/facing states")
                for variant in state["variants"].values():
                    variant_model = ROOT / "src/main/resources/assets/huhumn/models" / (variant["model"].split(":", 1)[1] + ".json")
                    if not variant_model.is_file():
                        raise ValueError(f"Missing city population hub model: {variant_model.relative_to(ROOT)}")
            elif variants != facings:
                raise ValueError(f"{block_id} must have four horizontal blockstate variants")
            with model_path.open("r",encoding="utf-8") as file:
                model=json.load(file)
            if model.get("parent")!="block/block" or not model.get("elements"):
                raise ValueError(f"{block_id} needs a custom 3D block model")
            with item_path.open("r",encoding="utf-8") as file:
                item_model=json.load(file)
            if item_model.get("parent")!=f"huhumn:block/{block_id}":
                raise ValueError(f"{block_id} item model must point to block model")
            with loot_path.open("r",encoding="utf-8") as file:
                loot=json.load(file)
            entries=loot.get("pools",[{}])[0].get("entries",[])
            if not entries or entries[0].get("name")!=f"huhumn:{block_id}":
                raise ValueError(f"{block_id} must drop itself")
            with recipe_path.open("r",encoding="utf-8") as file:
                recipe=json.load(file)
            if recipe.get("result",{}).get("item")!=f"huhumn:{block_id}":
                raise ValueError(f"{block_id} needs a shaped recipe")

        for texture_name in ("city_metal","trash_bin","lamp_glass","bus_stop","traffic_cone","mailbox"):
            texture_path=ROOT / f"src/main/resources/assets/huhumn/textures/block/{texture_name}.png"
            if not texture_path.is_file():
                raise ValueError(f"Missing city texture: {texture_name}")
            raw=texture_path.read_bytes()
            if len(raw)<24 or raw[:8]!=bytes((137,80,78,71,13,10,26,10)):
                raise ValueError(f"Invalid city texture PNG: {texture_name}")
            if (int.from_bytes(raw[16:20],"big"),int.from_bytes(raw[20:24],"big"))!=(16,16):
                raise ValueError(f"{texture_name} must be a vanilla-sized 16x16 texture")

        cup_state_path = ROOT / "src/main/resources/assets/huhumn/blockstates/paper_cup.json"
        cup_model_path = ROOT / "src/main/resources/assets/huhumn/models/block/paper_cup.json"
        cup_loot_path = ROOT / "src/main/resources/data/huhumn/loot_tables/blocks/paper_cup.json"
        cup_recipe_path = ROOT / "src/main/resources/data/huhumn/recipes/paper_cup.json"
        for required_path in (cup_state_path, cup_model_path, cup_loot_path, cup_recipe_path):
            if not required_path.is_file():
                raise ValueError(f"Missing placeable paper cup resource: {required_path.relative_to(ROOT)}")
        with cup_state_path.open("r", encoding="utf-8") as file:
            cup_state = json.load(file)
        if cup_state.get("variants", {}).get("", {}).get("model") != "huhumn:block/paper_cup":
            raise ValueError("Paper cup blockstate must point to its 3D block model")
        with cup_model_path.open("r", encoding="utf-8") as file:
            cup_model = json.load(file)
        if cup_model.get("parent") != "block/block" or len(cup_model.get("elements", [])) < 3:
            raise ValueError("Paper cup needs a stepped 3D model")

        for index in range(8):
            REQUIRED_KEYS.add(f"item.huhumn.newspaper.headline.{index}")
            REQUIRED_KEYS.add(f"item.huhumn.newspaper.story.{index}")

        translations = {language: load_language(language) for language in LANGUAGES}
        reference = translations[LANGUAGES[0]]
        for language in LANGUAGES[1:]:
            keys = translations[language]
            if keys.keys() != reference.keys():
                raise ValueError(f"{language} translation keys do not match {LANGUAGES[0]}")

        print(
            f"Localization OK: {len(REQUIRED_KEYS)} keys in "
            f"{', '.join(LANGUAGES)}."
        )
        return 0
    except ValueError as error:
        print(f"Localization validation failed: {error}", file=sys.stderr)
        return 1

REQUIRED_KEYS.update({
    "gui.huhumn.dossier.headwear",
    "item.huhumn.gambler_hat",
    "gui.huhumn.gear.description.gambler_hat",
    "career.huhumn.outfit.denim_hoodie",
    "career.huhumn.outfit.striped_cardigan",
    "career.huhumn.outfit.courier_field_jacket",
    "career.huhumn.outfit.summer_shirt",
    "career.huhumn.headwear.none",
    "career.huhumn.headwear.baseball_cap",
    "career.huhumn.headwear.snapback",
    "career.huhumn.headwear.beanie",
    "career.huhumn.headwear.bucket_hat",
    "career.huhumn.headwear.flat_cap",
    "career.huhumn.headwear.pom_beanie",
    "career.huhumn.headwear.hard_hat",
    "career.huhumn.headwear.sun_hat",
    "career.huhumn.headwear.glasses",
    "career.huhumn.headwear.sunglasses",
    "career.huhumn.headwear.face_covering",
    "career.huhumn.headwear.scarf",
    "career.huhumn.headwear.headphones",
    "career.huhumn.headwear.beret",
    "career.huhumn.headwear.fedora",
    "career.huhumn.headwear.newsboy_cap",
    "career.huhumn.headwear.ushanka",
    "career.huhumn.headwear.cowboy_hat",
    "career.huhumn.headwear.trucker_cap",
    "career.huhumn.headwear.cycling_helmet",
    "career.huhumn.headwear.dock_beanie",
    "career.huhumn.headwear.sports_visor",
    "career.huhumn.headwear.chef_hat",
    "career.huhumn.headwear.police_cap",
    "career.huhumn.headwear.gambler_hat",
    "career.huhumn.headwear.trilby",
    "career.huhumn.headwear.bowler",
    "item.huhumn.urban_mask",
    "item.huhumn.urban_mask.tooltip",
    "item.huhumn.urban_hoodie",
    "item.huhumn.urban_hoodie.tooltip",
    "gui.huhumn.gear.description.urban_mask",
    "gui.huhumn.gear.description.urban_hoodie",
    "event.huhumn.death_accuse_1",
    "event.huhumn.death_accuse_2",
    "event.huhumn.death_accuse_3",
    "event.huhumn.death_accuse_4",
    "event.huhumn.death_grief_1",
    "event.huhumn.death_grief_2",
    "event.huhumn.death_grief_3",
    "event.huhumn.death_grief_4",
    "event.huhumn.death_panic_1",
    "event.huhumn.death_panic_2",
    "event.huhumn.death_panic_3",
    "event.huhumn.death_panic_4",
    "event.huhumn.death_shock_1",
    "event.huhumn.death_shock_2",
    "event.huhumn.death_shock_3",
    "event.huhumn.death_shock_4",
    "event.huhumn.corpse_found_1",
    "event.huhumn.corpse_found_2",
    "event.huhumn.corpse_found_3",
    "event.huhumn.corpse_found_4",
    "event.huhumn.body_removed",
})

REQUIRED_KEYS.update({
    "command.huhumn.cases.empty",
    "command.huhumn.cases.title",
    "command.huhumn.cases.entry",
    "command.huhumn.cases.not_found",
    "command.huhumn.cases.unknown_suspect",
    "command.huhumn.cases.unknown_victim",
    "command.huhumn.cases.detail",
    "case.huhumn.status.reported",
    "case.huhumn.status.dispatched",
    "case.huhumn.status.evidence",
    "case.huhumn.status.closed",
    "event.huhumn.police_case_opened",
    "event.huhumn.police_evidence_collected",
    "event.huhumn.police_cases_closed",
    "block.huhumn.city_population_hub",
    "block.huhumn.city_population_hub.enabled",
    "block.huhumn.city_population_hub.disabled",
    "command.huhumn.cases.witness_summary",
    "command.huhumn.cases.witness_entry",
    "command.huhumn.cases.witness_identified",
    "command.huhumn.cases.witness_unidentified",
})

REQUIRED_KEYS.update({
    "bubble.huhumn.police",
    "bubble.huhumn.surrender",
    "bubble.huhumn.murder_witness",
    "bubble.huhumn.heard_assault",
    "bubble.huhumn.heard_robbery",
    "bubble.huhumn.heard_threat",
    "bubble.huhumn.heard_murder",
    "bubble.huhumn.witnessed_assault",
    "bubble.huhumn.witnessed_robbery",
    "bubble.huhumn.witnessed_threat",
    "bubble.huhumn.suspicion_watchful",
    "bubble.huhumn.suspicion_suspicious",
    "bubble.huhumn.suspicion_alarmed",
    "bubble.huhumn.fear_armed",
    "bubble.huhumn.fear_memory",
    "bubble.huhumn.distrust",
    "bubble.huhumn.grief",
    "bubble.huhumn.outfit_disguise",
    "bubble.huhumn.outfit_mask",
    "bubble.huhumn.outfit_gambler_hat",
    "bubble.huhumn.outfit_city_cap",
    "dialogue.huhumn.outfit_disguise",
    "dialogue.huhumn.outfit_mask",
    "dialogue.huhumn.outfit_gambler_hat",
    "dialogue.huhumn.outfit_city_cap",
    "bubble.huhumn.first.calm",
    "bubble.huhumn.repeat.calm",
    "bubble.huhumn.trust.calm",
    "bubble.huhumn.armed.calm",
    "bubble.huhumn.first.friendly",
    "bubble.huhumn.repeat.friendly",
    "bubble.huhumn.trust.friendly",
    "bubble.huhumn.armed.friendly",
    "bubble.huhumn.first.nervous",
    "bubble.huhumn.repeat.nervous",
    "bubble.huhumn.trust.nervous",
    "bubble.huhumn.armed.nervous",
    "bubble.huhumn.first.bold",
    "bubble.huhumn.repeat.bold",
    "bubble.huhumn.trust.bold",
    "bubble.huhumn.armed.bold",
    "bubble.huhumn.first.lazy",
    "bubble.huhumn.repeat.lazy",
    "bubble.huhumn.trust.lazy",
    "bubble.huhumn.armed.lazy",
    "bubble.huhumn.first.curious",
    "bubble.huhumn.repeat.curious",
    "bubble.huhumn.trust.curious",
    "bubble.huhumn.armed.curious",
})

REQUIRED_KEYS.update({
    "dialogue.huhumn.topic.weather.rain",
    "dialogue.huhumn.topic.weather.storm",
    "dialogue.huhumn.topic.weather.clear",
    "dialogue.huhumn.topic.time.morning",
    "dialogue.huhumn.topic.time.afternoon",
    "dialogue.huhumn.topic.time.evening",
    "dialogue.huhumn.topic.time.night",
    "dialogue.huhumn.topic.routine.work",
    "dialogue.huhumn.topic.routine.home",
    "dialogue.huhumn.topic.routine.meeting",
    "dialogue.huhumn.topic.street.busy",
    "dialogue.huhumn.topic.street.quiet",
    "dialogue.huhumn.topic.relationship.friendly",
    "dialogue.huhumn.context.weather.calm",
    "dialogue.huhumn.context.weather.friendly",
    "dialogue.huhumn.context.weather.nervous",
    "dialogue.huhumn.context.weather.bold",
    "dialogue.huhumn.context.weather.lazy",
    "dialogue.huhumn.context.weather.curious",
    "dialogue.huhumn.context.time.calm",
    "dialogue.huhumn.context.time.friendly",
    "dialogue.huhumn.context.time.nervous",
    "dialogue.huhumn.context.time.bold",
    "dialogue.huhumn.context.time.lazy",
    "dialogue.huhumn.context.time.curious",
    "dialogue.huhumn.context.routine.calm",
    "dialogue.huhumn.context.routine.friendly",
    "dialogue.huhumn.context.routine.nervous",
    "dialogue.huhumn.context.routine.bold",
    "dialogue.huhumn.context.routine.lazy",
    "dialogue.huhumn.context.routine.curious",
    "dialogue.huhumn.context.street.calm",
    "dialogue.huhumn.context.street.friendly",
    "dialogue.huhumn.context.street.nervous",
    "dialogue.huhumn.context.street.bold",
    "dialogue.huhumn.context.street.lazy",
    "dialogue.huhumn.context.street.curious",
    "dialogue.huhumn.followup.calm",
    "dialogue.huhumn.followup.friendly",
    "dialogue.huhumn.followup.nervous",
    "dialogue.huhumn.followup.bold",
    "dialogue.huhumn.followup.lazy",
    "dialogue.huhumn.followup.curious",
    "bubble.huhumn.context.weather",
    "bubble.huhumn.context.time",
    "bubble.huhumn.context.routine",
    "bubble.huhumn.context.street",
    "bubble.huhumn.followup",
})

REQUIRED_KEYS.update({
    "career.huhumn.extraction_started",
    "career.huhumn.extraction_failed",
    "career.huhumn.extraction_death",
    "career.huhumn.extraction_bonus",
    "career.huhumn.streak_bonus",
    "career.huhumn.rank_up",
    "gui.huhumn.contracts.extraction_header",
    "gui.huhumn.contracts.extraction_hint",
    "gui.huhumn.contracts.extraction_progress",
    "gui.huhumn.contracts.profile",
    "gui.huhumn.contracts.rank",
    "gui.huhumn.contracts.briefing",
})

if __name__ == "__main__":
    raise SystemExit(main())

REQUIRED_KEYS.update({
    "gui.huhumn.dossier.headwear",
    "item.huhumn.gambler_hat",
    "gui.huhumn.gear.description.gambler_hat",
    "career.huhumn.outfit.denim_hoodie",
    "career.huhumn.outfit.striped_cardigan",
    "career.huhumn.outfit.courier_field_jacket",
    "career.huhumn.outfit.summer_shirt",
    "career.huhumn.headwear.none",
    "career.huhumn.headwear.baseball_cap",
    "career.huhumn.headwear.snapback",
    "career.huhumn.headwear.beanie",
    "career.huhumn.headwear.bucket_hat",
    "career.huhumn.headwear.flat_cap",
    "career.huhumn.headwear.pom_beanie",
    "career.huhumn.headwear.hard_hat",
    "career.huhumn.headwear.sun_hat",
    "career.huhumn.headwear.glasses",
    "career.huhumn.headwear.sunglasses",
    "career.huhumn.headwear.face_covering",
    "career.huhumn.headwear.scarf",
    "career.huhumn.headwear.headphones",
    "career.huhumn.headwear.beret",
    "career.huhumn.headwear.fedora",
    "career.huhumn.headwear.newsboy_cap",
    "career.huhumn.headwear.ushanka",
    "career.huhumn.headwear.cowboy_hat",
    "career.huhumn.headwear.trucker_cap",
    "career.huhumn.headwear.cycling_helmet",
    "career.huhumn.headwear.dock_beanie",
    "career.huhumn.headwear.sports_visor",
    "career.huhumn.headwear.chef_hat",
    "career.huhumn.headwear.police_cap",
    "career.huhumn.headwear.gambler_hat",
    "career.huhumn.headwear.trilby",
    "career.huhumn.headwear.bowler",
})
