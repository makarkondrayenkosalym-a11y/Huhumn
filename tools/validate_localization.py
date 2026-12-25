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
    "dialogue.huhumn.grief",
    "event.huhumn.death_grief",
    "event.huhumn.death_accuse",
    "event.huhumn.death_panic",
    "event.huhumn.death_shock",
    "event.huhumn.social_weather",
    "event.huhumn.social_weather_reply",
    "event.huhumn.social_city",
    "event.huhumn.social_city_reply",
    "event.huhumn.social_news",
    "event.huhumn.social_news_reply",
    "event.huhumn.social_plans",
    "event.huhumn.social_plans_reply",
    "event.huhumn.social_friends",
    "event.huhumn.social_friends_reply",
    "event.huhumn.social_argument",
    "event.huhumn.social_argument_reply",
}
for family in ("armed", "trust", "first", "repeat"):
    REQUIRED_KEYS.update(
        f"dialogue.huhumn.{family}.{personality}"
        for personality in PERSONALITIES
    )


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


if __name__ == "__main__":
    raise SystemExit(main())
