#!/usr/bin/env python3
"""Regression checks for the persistent Huhumn police casebook and scene-investigation AI."""
from __future__ import annotations

import json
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
        cases = read("src/main/java/ru/huhumn/police/CrimeCaseSavedData.java")
        police = read("src/main/java/ru/huhumn/police/PoliceManager.java")
        npc = read("src/main/java/ru/huhumn/entity/HumanNpcEntity.java")
        main_class = read("src/main/java/ru/huhumn/Huhumn.java")
        workflow = read(".github/workflows/build.yml")
        ru = json.loads(read("src/main/resources/assets/huhumn/lang/ru_ru.json"))
        en = json.loads(read("src/main/resources/assets/huhumn/lang/en_us.json"))

        require(cases, (
            "extends SavedData", "getDataStorage().computeIfAbsent",
            'DATA_NAME = "huhumn_crime_cases"', '"CaseFiles"',
            "MAX_CASES = 128", "createCase(", "markDispatched(",
            "markSceneExamined(", "closeCasesForSuspect(",
            "getEvidenceScore()", "getStatusKey()", "Witnesses",
            "addWitnessStatements(", "getWitnessCount()", "getWitnessStatements()",
            "getAverageWitnessReliability()", "identifiedSuspect",
        ), "Persistent bounded casebook and evidence scoring")
        require(police, (
            "CrimeCaseSavedData.get(level)", "dispatchInternal(",
            "beginPoliceInvestigation(", "completeSceneInvestigation(", "addWitnessStatements(",
            'closeCasesForSuspect(suspect.getUUID(), "arrested")',
        ), "Police dispatch, case lifecycle and arrest integration")
        require(npc, (
            "class PoliceInvestigationGoal extends Goal",
            "policeInvestigationCaseId", "PoliceInvestigationUntil",
            "PoliceManager.completeSceneInvestigation",
            "beginPoliceInvestigation(BlockPos scene, int caseId)",
            "identifyingWitnesses",
        ), "Persistent officer assignment and on-site examination AI")
        require(main_class, (
            'Commands.literal("cases")', 'Commands.literal("inspect")',
            "CrimeCaseSavedData.get(level).getRecent",
            "CrimeCaseSavedData.get(level).getCase",
            "WitnessStatement", "command.huhumn.cases.witness_summary",
            "command.huhumn.cases.witness_entry",
        ), "Administrator casebook commands")
        require(workflow, "tools/validate_crime_cases.py",
                "CI runs the crime casebook regression validator")

        expected = set("""command.huhumn.cases.empty command.huhumn.cases.title
command.huhumn.cases.entry command.huhumn.cases.not_found
command.huhumn.cases.unknown_suspect command.huhumn.cases.unknown_victim
command.huhumn.cases.detail command.huhumn.cases.witness_summary
command.huhumn.cases.witness_entry command.huhumn.cases.witness_identified
command.huhumn.cases.witness_unidentified case.huhumn.status.reported
case.huhumn.status.dispatched case.huhumn.status.evidence
case.huhumn.status.closed event.huhumn.police_case_opened
event.huhumn.police_evidence_collected event.huhumn.police_cases_closed""".split())
        if not expected.issubset(ru) or not expected.issubset(en):
            raise ValueError("RU/EN files are missing one or more casebook strings")
        if set(ru) != set(en):
            raise ValueError("RU and EN localization keys differ")

        print(
            "Crime casebook validation OK: bounded SavedData persistence, anonymous/identified "
            "reports, evidence scoring, saved officer assignments, on-scene investigation, "
            "arrest resolution, admin list/inspect commands and matching RU/EN strings."
        )
        return 0
    except (OSError, ValueError, json.JSONDecodeError) as error:
        print(f"Crime casebook validation failed: {error}", file=sys.stderr)
        return 1


if __name__ == "__main__":
    raise SystemExit(main())
