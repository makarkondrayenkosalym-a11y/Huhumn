#!/usr/bin/env python3
"""Static regression checks for Huhumn career, suspicion and routine integration."""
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


def read_bytes(relative: str) -> bytes:
    path = ROOT / relative
    if not path.is_file():
        raise ValueError(f"Missing required file: {relative}")
    return path.read_bytes()


def require(source: str, tokens: tuple[str, ...], label: str) -> None:
    missing = [token for token in tokens if token not in source]
    if missing:
        raise ValueError(f"{label} is missing required code markers: {', '.join(missing)}")


def main() -> int:
    try:
        entity = read("src/main/java/ru/huhumn/entity/HumanNpcEntity.java")
        police = read("src/main/java/ru/huhumn/police/PoliceManager.java")
        gunfire = read("src/main/java/ru/huhumn/combat/GunfireReactionManager.java")
        request_packet = read("src/main/java/ru/huhumn/network/ContractBoardRequestPacket.java")
        action_packet = read("src/main/java/ru/huhumn/network/NpcActionPacket.java")
        contract_limiter = read("src/main/java/ru/huhumn/network/ContractActionRateLimiter.java")
        board_screen = read("src/main/java/ru/huhumn/client/screen/ContractBoardScreen.java")
        client_input = read("src/main/java/ru/huhumn/client/HuhumnClientInput.java")
        accept_packet = read("src/main/java/ru/huhumn/network/ContractAcceptPacket.java")
        cancel_packet = read("src/main/java/ru/huhumn/network/ContractCancelPacket.java")
        routine = read("src/main/java/ru/huhumn/entity/NpcRoutine.java")
        career = read("src/main/java/ru/huhumn/career/CareerManager.java")
        board_packet = read("src/main/java/ru/huhumn/network/ContractBoardDataPacket.java")
        request_packet = read("src/main/java/ru/huhumn/network/ContractBoardRequestPacket.java")
        dossier = read("src/main/java/ru/huhumn/client/screen/TargetDossierScreen.java")
        portrait = read("src/main/java/ru/huhumn/client/renderer/NpcPortraitTexture.java")
        facial_hair = read("src/main/java/ru/huhumn/client/renderer/NpcFacialHair.java")
        main_class = read("src/main/java/ru/huhumn/Huhumn.java")
        gear_packet = read("src/main/java/ru/huhumn/network/GearPurchasePacket.java")
        progression = read("src/main/java/ru/huhumn/career/CareerProgression.java")
        gear_screen = read("src/main/java/ru/huhumn/client/screen/GearShopScreen.java")
        city_cap_item = read("src/main/java/ru/huhumn/item/CityCapArmorItem.java")
        city_cap_model = read("src/main/java/ru/huhumn/client/renderer/CityCapArmorModel.java")
        gambler_hat_item = read("src/main/java/ru/huhumn/item/GamblerHatArmorItem.java")
        gambler_hat_model = read("src/main/java/ru/huhumn/client/renderer/GamblerHatArmorModel.java")
        gambler_hat_model_json = json.loads(read("src/main/resources/assets/huhumn/models/item/gambler_hat.json"))
        armor_material = read("src/main/java/ru/huhumn/item/TacticalArmorMaterial.java")
        streetwear_material = read("src/main/java/ru/huhumn/item/StreetwearArmorMaterial.java")
        streetgear_material = read("src/main/java/ru/huhumn/item/StreetGearArmorMaterial.java")
        witness_envelope_item = read("src/main/java/ru/huhumn/item/WitnessEnvelopeItem.java")
        body_accessory_layer = read("src/main/java/ru/huhumn/client/renderer/NpcBodyAccessoryLayer.java")
        smoking_item = read("src/main/java/ru/huhumn/item/CigaretteItem.java")
        first_aid_item = read("src/main/java/ru/huhumn/item/FirstAidKitItem.java")
        adrenaline_item = read("src/main/java/ru/huhumn/item/AdrenalineInjectorItem.java")
        robbery_rewards = read("src/main/java/ru/huhumn/entity/StreetRobberyRewards.java")
        supply_screen = read("src/main/java/ru/huhumn/client/screen/SupplyShopScreen.java")
        npc_model = read("src/main/java/ru/huhumn/client/renderer/HumanNpcModel.java")
        npc_renderer = read("src/main/java/ru/huhumn/client/renderer/HumanNpcRenderer.java")
        npc_hair_layer = read("src/main/java/ru/huhumn/client/renderer/NpcHairLayer.java")
        npc_backpack_layer = read("src/main/java/ru/huhumn/client/renderer/NpcBackpackLayer.java")
        client_events = read("src/main/java/ru/huhumn/client/HuhumnClientEvents.java")
        appearance = read("src/main/java/ru/huhumn/entity/NpcAppearance.java")
        skin_texture = read("src/main/java/ru/huhumn/client/renderer/NpcSkinTexture.java")
        coffee_item = read("src/main/java/ru/huhumn/item/CoffeeItem.java")
        newspaper_item = read("src/main/java/ru/huhumn/item/CityNewspaperItem.java")
        client_keys = read("src/main/java/ru/huhumn/client/HuhumnClientEvents.java")
        gradle = read("gradle.properties")
        mods_toml = read("src/main/resources/META-INF/mods.toml")
        city_block = read("src/main/java/ru/huhumn/block/CityPropBlock.java")
        city_bench = read("src/main/java/ru/huhumn/block/CityBenchBlock.java")
        bench_seat = read("src/main/java/ru/huhumn/entity/BenchSeatEntity.java")
        paper_cup_block = read("src/main/java/ru/huhumn/block/PaperCupBlock.java")
        age_group = read("src/main/java/ru/huhumn/entity/NpcAgeGroup.java")
        corpse = read("src/main/java/ru/huhumn/entity/HumanCorpseEntity.java")
        corpse_model = read("src/main/java/ru/huhumn/client/renderer/HumanCorpseModel.java")
        corpse_renderer = read("src/main/java/ru/huhumn/client/renderer/HumanCorpseRenderer.java")

        ru = json.loads(read("src/main/resources/assets/huhumn/lang/ru_ru.json"))
        en = json.loads(read("src/main/resources/assets/huhumn/lang/en_us.json"))
        if ru.keys() != en.keys():
            raise ValueError("Russian and English translation key sets differ")

        profiles = re.findall(
            r'^\s{4}[A-Z_]+\("([a-z_]+)",\s*([\d_]+)L,\s*([\d_]+)L\)[,;]$',
            routine, re.MULTILINE)
        if len(profiles) != 6:
            raise ValueError(f"Expected six routine profiles, found {len(profiles)}")
        for routine_id, start_text, end_text in profiles:
            start = int(start_text.replace("_", ""))
            end = int(end_text.replace("_", ""))
            if not (0 <= start < 24000 and 0 <= end < 24000) or start == end:
                raise ValueError(f"Invalid activity window for routine {routine_id}")
            active_ticks = end - start if start < end else 24000 - start + end
            if not (0 < active_ticks < 24000):
                raise ValueError(f"Invalid active-time calculation for routine {routine_id}")
            if routine_id == "night_owl" and start <= end:
                raise ValueError("Night-owl schedule must cross midnight")
            for key in (f"career.huhumn.routine.{routine_id}",
                        f"career.huhumn.routine.hours.{routine_id}"):
                if key not in ru or key not in en:
                    raise ValueError(f"Missing routine translation: {key}")

        for key in ("gui.huhumn.dossier.routine", "gui.huhumn.dossier.hours",
                    "gui.huhumn.dossier.routine_bonus", "career.huhumn.routine_bonus"):
            if key not in ru or key not in en:
                raise ValueError(f"Missing routine/career translation: {key}")

        require(routine, (
            "EARLY_BIRD",
            "NIGHT_OWL",
            "fromAppearance",
            "Math.floorMod(dayTime, 24_000L)",
            "return time >= startTick || time < endTick",
            "enum Destination",
            "public Destination destinationAt(long dayTime)",
            "Destination.HOME",
            "Destination.WORK",
            "Destination.MEETING",
        ), "Routine model and daily destination schedule")

        require(entity, (
            'private static final double POLICE_MOVEMENT_SPEED = 0.29D;',
            'double movementSpeed = isPoliceOfficer()',
            '? POLICE_MOVEMENT_SPEED : getPersonality().movementSpeed();',
            'if (damaged && !level().isClientSide && attacker != null && !isDeadOrDying())',
            '!isKnockedDown() && !isSurrendering() && !isRetaliating() && super.canUse()',
            '!isKnockedDown() && !isSurrendering() && !isRetaliating() && super.canContinueToUse()',
            "spreadMurderRumor",
            "rememberRumoredMurder",
            "lastRumoredMurderNpcName",
            'memoryTag.putString("LastRumoredMurderNpcName"',
            'memoryTag.getString("LastRumoredMurderNpcName")',
            'case "murder"',
            "getRoutine()",
            "NpcRoutine.fromAppearance",
            "public boolean isWithinDailyActivityWindow()",
            "ROUTINE_POI_SEARCH_RADIUS = 48",
            "ROUTINE_POI_REVISIT_TICKS = 24_000L",
            "new DailyDestinationGoal()",
            "class DailyDestinationGoal extends Goal",
            "PoiTypeTags.ACQUIRABLE_JOB_SITE",
            "PoiTypes.HOME",
            "PoiTypes.MEETING",
            "getPoiManager().findClosest(",
            "PoiManager.Occupancy.ANY",
            "serverLevel.hasChunkAt(candidate)",
            "goalSelector.addGoal(7, new DailyDestinationGoal())",
            "goalSelector.addGoal(10, new WaterAvoidingRandomStrollGoal",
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
        ), "NPC suspicion and routine memory")

        require(main_class, (
            "ContractBoardRequestPacket.clearForServerStop()",
            "GunfireReactionManager.clearForServerStop()",
            "remainingMurderRumorSlots = 3",
            "witness.spreadMurderRumor(deceased, identifiedAttacker)",
            "remainingMurderRumorSlots--",
        ), "Bounded direct-witness murder rumours")

        require(ru, (
            "dialogue.huhumn.heard_murder",
        ), "Russian murder rumour localization")
        require(en, (
            "dialogue.huhumn.heard_murder",
        ), "English murder rumour localization")

        require(police, (
            "MAX_TRACKED_SUSPECTS = 256",
            "trimDispatchMap",
            "while (LAST_DISPATCH_BY_PLAYER.size() > MAX_TRACKED_SUSPECTS)",
            "LAST_DISPATCH_BY_PLAYER.clear()",
        ), "Bounded police cooldown cache")

        require(request_packet, (
            "MAX_TRACKED_PLAYERS = 512",
            "trimRecentRequests",
            "while (LAST_REQUEST_BY_PLAYER.size() > MAX_TRACKED_PLAYERS)",
            "clearForServerStop",
        ), "Bounded board request cache")

        require(gunfire, (
            "MAX_TRACKED_SHOOTERS = 512",
            "trimRecentShooters",
            "while (LAST_SCAN_BY_SHOOTER.size() > MAX_TRACKED_SHOOTERS)",
            "clearForServerStop",
        ), "Bounded gunfire shooter cache")

        require(action_packet, (
            "ACTION_COOLDOWN_TICKS = 6L",
            "HuhumnLastNpcActionTick",
            "now - lastAction < ACTION_COOLDOWN_TICKS",
        ), "NPC action packet rate limiter")

        require(contract_limiter, (
            "HuhumnLastContractActionPacketTick",
            "ACTION_COOLDOWN_TICKS = 5L",
            "now - lastAction < ACTION_COOLDOWN_TICKS",
        ), "Contract action packet rate limiter")
        require(accept_packet, (
            "ContractActionRateLimiter.allow(player)",
        ), "Contract acceptance rate limit")
        require(cancel_packet, (
            "ContractActionRateLimiter.allow(player)",
        ), "Contract cancellation rate limit")
        require(board_screen, (
            "lastKnownBoard",
            "clearCachedBoard",
            "lastKnownBoard = board",
            "screen.cancelButton.active = screen.receivedServerData && board.activeTarget() != null",
        ), "Contract board client cache and cached controls")
        require(client_input, (
            "ClientPlayerNetworkEvent.LoggingOut",
            "ContractBoardScreen.clearCachedBoard()",
        ), "Contract board cache session cleanup")

        require(career, (
            "NpcRoutine",
            'private static final String LEGACY_ACTIVE_DIMENSION = "ActiveDimension";',
            "data.getUUID(ACTIVE_TARGET).equals(deceased.getUUID())",
            "data.remove(LEGACY_ACTIVE_DIMENSION)",
            "hasIdentifiedPlayerSince(attacker, acceptedAt)",
            "hasRecentSuspicionOf(attacker, acceptedAt, 70)",
            'data.getLong("AcceptedAt")',
            "ROUTINE_CONTRACT_BONUS",
            "routineBonusEarned",
            "deceased.isWithinDailyActivityWindow()",
            "memoryWitnesses",
            "sceneObservers",
            "syncBoard(player)",
        ), "Career resolution and timing bonus")

        require(career, (
            "EXTRACTION_RADIUS_BLOCKS = 64",
            "EXTRACTION_TIME_LIMIT_TICKS = 2_400",
            "EXTRACTION_REWARD_CREDITS = 35",
            "CLEAN_STREAK_MILESTONE = 3",
            "tickExtraction(player)",
            "hasNearbyPolice(player, data)",
            "completeExtraction(player, data)",
            "failExtraction(player, data)",
            '"ExtractionDimension"',
            '"ExtractionDeadline"',
            '"PendingGrade"',
            'data.putInt("CurrentStreak", 0)',
            'data.putInt("BestStreak"',
            '"career.huhumn.extraction_started"',
            '"career.huhumn.extraction_failed"',
            "copyOnClone(Player original, Player replacement, boolean wasDeath)",
        ), "Contract extraction, death/timeout failure, persistent clean streak and rank promotion")
        require(career, (
            "tierRewardPercent(int tier)", "tierExperienceBonus(int tier)",
            "challengeRewardPercent(int challenge)", "challengeExperienceBonus(int challenge)",
            '"ActiveTier"', '"ActiveChallenge"', '"PendingChallengeComplete"',
            '"PendingChallengeCredits"', '"PendingChallengeXp"',
        ), "Rank-unlocked contract tiers and persistent bonus objectives")
        require(career, (
            "countNearbyResidents(HumanNpcEntity target)",
            "target.getBoundingBox().inflate(24.0D)",
            "selectComplication(HumanNpcEntity target",
            "COMPLICATION_CROWDED", "COMPLICATION_WATCHFUL", "COMPLICATION_PATROL",
            "witnessRadius = complication == COMPLICATION_CROWDED ? 80.0D : 64.0D",
            "observerRadiusSquared = complication == COMPLICATION_CROWDED ? 676.0D : 324.0D",
            "suspicionLimit = complication == COMPLICATION_WATCHFUL ? 18 : 35",
            '"ActiveActivityCount"', '"ActiveComplication"',
            "hasNearbyPolice(ServerPlayer player, CompoundTag data)",
        ), "Bounded street activity and target-specific contract complications")
        require(board_packet, (
            "offer.female()",
            "offer.bodyType()",
            "offer.hairStyle()",
            "offer.outfitVariant()", "offer.headwearVariant()",
            "board.abandoned()",
            "buffer.readBoolean()",
            "clamp(buffer.readVarInt(), 0, 17)",
            "clamp(buffer.readVarInt(), 0, 63)",
            "clamp(buffer.readVarInt(), 0, 27)",
            "offer.headwearVariant()",
            "offer.tier()", "offer.challenge()", "board.activeTier()", "board.activeChallenge()",
            "offer.activityCount()", "offer.complication()",
            "board.activeActivityCount()", "board.activeComplication()",
            "clamp(buffer.readVarInt(), 0, 12)", "clamp(buffer.readVarInt(), 0, 3)",
            "clamp(buffer.readVarInt(), 0, 3)", "clamp(buffer.readVarInt(), 0, 2)",
        ), "Career board packet with appearance and tier/objective payload")

        require(dossier, (
            'case 12 -> "ponytail"', 'case 13 -> "bun"', 'case 14 -> "curly"',
            'case 15 -> "braids"', 'case 16 -> "bob"', 'case 17 -> "textured_crop"',
            "offer.routine()", "headwearKey(offer.headwearVariant())",
            "offer.tier()", "CareerManager.challengeRewardPercent(offer.challenge())",
            "offer.activityCount()", "offer.complication()",
            '"gui.huhumn.dossier.contract_tier"', '"gui.huhumn.dossier.challenge"',
            '"gui.huhumn.dossier.environment"',
            "routine.hoursTranslationKey()",
            "ROUTINE_CONTRACT_BONUS",
            "private static final int COMPACT_LINE_HEIGHT = 9",
            "private boolean compactLayout()", "compactDetails()", "compactContentHeight()",
            "compactBehaviourComponents()", "font.split(component", "drawWrappedText(",
            "Math.max(0, compactContentHeight() - viewportHeight)",
            "private int wrappedTextHeight(",
            "graphics.enableScissor(",
            "graphics.disableScissor()",
            "public boolean mouseScrolled(",
            "scrollOffset",
            "drawCompactDetail(",
        ), "Responsive, scrollable target dossier")
        if "dimension.equals(data.getString(ACTIVE_DIMENSION))" in career:
            raise ValueError("Contract resolution must follow the target UUID across dimensions")

        require(request_packet, (
            "REQUEST_COOLDOWN_TICKS",
            "LAST_REQUEST_BY_PLAYER",
            "context.setPacketHandled(true)",
        ), "Career board request limiter")

        packet_ids = []
        for line in main_class.splitlines():
            if "NETWORK.messageBuilder(" in line:
                parts = line.split("NETWORK.messageBuilder(", 1)[1].split(",")
                if len(parts) < 2:
                    raise ValueError("Could not read a registered network packet ID")
                packet_ids.append(parts[1].strip())
        if not packet_ids:
            raise ValueError("No registered network packet IDs found")
        if len(packet_ids) != len(set(packet_ids)):
            raise ValueError("Duplicate network packet IDs detected")
        if len(packet_ids) != 6:
            raise ValueError(f"Expected six registered packet IDs, found {len(packet_ids)}")

        protocol_line = next(
            (line for line in main_class.splitlines()
             if "PROTOCOL_VERSION" in line and "=" in line), "")
        protocol_parts = protocol_line.split('"')
        if len(protocol_parts) < 2 or protocol_parts[1] != "12":
            raise ValueError("Network protocol must be 12 after adding city activity and target complications")

        career_key_line = next(
            (line for line in client_keys.splitlines()
             if "CAREER_KEY" in line and "new KeyMapping" in line), "")
        if "GLFW_KEY_P" not in career_key_line:
            raise ValueError("Career key must remain P (vanilla Advancements uses L)")

        if "mod_version=0.76.4" not in gradle:
            raise ValueError("gradle.properties must declare mod_version=0.76.4")
        if "minecraft_version_range=[1.20.1,1.20.2)" not in gradle:
            raise ValueError("Huhumn must only claim support for Minecraft 1.20.1")
        if "forge_version_range=[47.3.10,48)" not in gradle:
            raise ValueError("Huhumn must only claim supported Forge 47.x releases")

        require(main_class, (
            'private static final String PROTOCOL_VERSION = "12";',
            "GearPurchasePacket.class, 5, NetworkDirection.PLAY_TO_SERVER",
            "TACTICAL_HELMET", "BALLISTIC_VEST", "FIELD_TROUSERS", "COMBAT_BOOTS", "CITY_CAP",
            "CityCapArmorMaterial", "CityCapArmorItem", "GAMBLER_HAT", "GamblerHatArmorItem",
            "URBAN_MASK", "URBAN_HOODIE", "StreetwearArmorMaterial",
            "UNDERCOVER_JACKET", "URBAN_CARGO_TROUSERS", "WITNESS_ENVELOPE",
            "BURNER_PHONE", "BurnerPhoneItem", "CREATIVE_TABS", "ITEMS_TAB",
            "itemGroup.huhumn.items", "output.accept(CIGARETTE.get())", "output.accept(GAMBLER_HAT.get())",
            "FIRST_AID_KIT", "ADRENALINE_INJECTOR", "FirstAidKitItem", "AdrenalineInjectorItem",
        ), "Tactical equipment and consolidated main creative tab")
        if "CIGARETTE_TAB" in main_class or "itemGroup.huhumn.cigarettes" in ru or "itemGroup.huhumn.cigarettes" in en:
            raise ValueError("The duplicate cigarette creative tab must remain removed")
        require(gear_packet, (
            "buffer.writeUtf(gearId, 32)", "buffer.readUtf(32)",
            "ContractActionRateLimiter.allow(player)",
            "CareerManager.purchaseGear(player, packet.gearId)",
        ), "Server-authoritative equipment packet")
        require(career, (
            "public static boolean purchaseGear(ServerPlayer player, String gearId)",
            "private static GearSpec gearSpec(String id)",
            'case "tactical_helmet"', 'case "city_cap"', 'case "urban_mask"', 'case "urban_hoodie"', 'case "combat_boots"',
            'case "field_trousers"', 'case "ballistic_vest"',
            'case "undercover_jacket"', 'case "cargo_trousers"', 'case "witness_envelope"', 'case "burner_phone"',
            'case "first_aid_kit"', 'case "adrenaline_injector"', 'case "spyglass"', 'case "gambler_hat"',
            "Items.SPYGLASS", "STAKEOUT_REQUIRED_TICKS", "isStakeoutObservationValid",
            "onPlayerTick(TickEvent.PlayerTickEvent event)", "StakeoutComplete",
            "data.putInt(\"StakeoutTicks\", next)", "data.putBoolean(\"StakeoutComplete\", false)",
            "target.isWithinDailyActivityWindow()", "player.getUseItem().is(Items.SPYGLASS)",
            "player.getLookAngle().dot(toTarget.normalize()) >= 0.985D",
            "STAKEOUT_REWARD_CREDITS", "STAKEOUT_REWARD_XP",
            "CareerProgression.thresholdForRank", "getExperience(Player player)",
            "contractBonusPercent", "player.getInventory().add(stack)",
            'data.putInt("Credits", credits - paid)',
        ), "Whitelisted credit/XP gear shop")
        require(board_packet, (
            "board.stakeoutTicks()", "board.stakeoutComplete()",
            "board.extractionActive()", "board.extractionTicksRemaining()", "board.currentStreak()",
            "EXTRACTION_TIME_LIMIT_TICKS", "extractionTicksRemaining,",
        ), "Stakeout progress synchronized through the versioned career board packet")
        require(progression, (
            "RANK_THRESHOLDS={0,60,150,300,600,1100,1800}",
            "rankIndex", "xpToNext", "progress", "rankTranslationKey",
            "CONTRACT_BONUS_PERCENT", "contractBonusPercent", "perkTranslationKey",
        ), "Career rank progression")
        require(entity, (
            "SURRENDER_TICKS", "isSurrendering()", "tryStartSurrender",
            "beginSurrender(Player threat)", "class SurrenderGoal extends Goal",
            'tag.putInt("SurrenderTicks"', 'tag.contains("SurrenderTicks")',
            'tag.putDouble("SurrenderLookX"', 'tag.putDouble("SurrenderLookY"',
            'tag.putDouble("SurrenderLookZ"', 'Double.isFinite(lookX)'
        ), "Damage-driven surrender, persistence and hands-up AI state")
        require(npc_model, (
            "entity.isSurrendering()", "this.rightArm.xRot = -2.72F",
            "this.leftArm.xRot = -2.72F",
        ), "Visible surrender animation on the humanoid NPC model")
        require(first_aid_item, (
            "HEAL_AMOUNT = 7.0F", "MobEffects.MOVEMENT_SLOWDOWN",
            "MobEffects.WEAKNESS", "MobEffects.REGENERATION",
        ), "Field medical kit and treatment effects")
        require(adrenaline_item, (
            "BOOST_TICKS = 180", "MobEffects.MOVEMENT_SPEED", "MobEffects.JUMP",
            "MobEffects.DIG_SPEED", "AFTEREFFECT_TIMER", "MobEffects.WEAKNESS",
            "tickAftereffect(TickEvent.PlayerTickEvent event)",
        ), "Adrenaline burst and delayed weakness after-effect")
        require(gear_screen, (
            '"first_aid_kit"', '"adrenaline_injector"', '"spyglass"', '"gambler_hat"', "Items.SPYGLASS", "scrollOffset",
            "mouseScrolled(double mouseX, double mouseY, double delta)",
            "graphics.enableScissor", "gui.huhumn.gear.scroll_hint",
            "cardHeight() { return compactLayout() ? 60 : 74; }",
            "drawWrappedText(graphics, description", "font.split(component",
            "cw - 36 - buttonWidth - 14", "y + (ch - 23)",
            "new GearPurchasePacket(entry.id())", "updateButtons()", "scrollOffset",
            '"urban_mask"', '"urban_hoodie"', '"undercover_jacket"', '"cargo_trousers"', '"witness_envelope"',
        ), "Fifteen-entry armory with player streetwear disguise and compact-screen scrolling")
        require(board_screen, (
            "CareerProgression.perkTranslationKey(xp)", "String perk=",
            "board.stakeoutComplete()", "board.stakeoutTicks()",
            "board.extractionActive()", "gui.huhumn.contracts.extraction_progress",
            "o.routine().hoursTranslationKey()", "board.currentStreak()",
            "o.tier()", "o.challenge()", "board.activeTier()", "board.activeChallenge()",
            "o.activityCount()", "o.complication()", "board.activeActivityCount()", "board.activeComplication()",
            '"gui.huhumn.contracts.offer_meta"', '"gui.huhumn.contracts.active_meta"',
            '"gui.huhumn.contracts.offer_environment"', "int first=top+104",
            "gui.huhumn.contracts.stakeout_progress",
            "int first=top+104",
        ), "Visible career perks, stakeout progress and updated contract-board layout")
        require(dossier, (
            "gui.huhumn.dossier.stakeout_note", "CareerManager.STAKEOUT_REWARD_CREDITS",
            "compactContentHeight()", "compactBehaviourHeight(contentWidth)",
            "private int drawCompactDetail(", "font.split(component",
        ), "Dossier explains optional stakeout objective with dynamic responsive layout")
        require(armor_material, (
            "implements ArmorMaterial", "getDurabilityForType", "getDefenseForType",
            'return "huhumn:tactical";', "SoundEvents.ARMOR_EQUIP_IRON",
        ), "Tactical armor material")
        require(streetwear_material, (
            "implements ArmorMaterial", "getDurabilityForType", "getDefenseForType",
            'return "huhumn:streetwear";', "SoundEvents.ARMOR_EQUIP_LEATHER",
            "Ingredient.of(Items.LEATHER)",
        ), "Cosmetic streetwear armor material")
        require(streetgear_material, (
            "implements ArmorMaterial", "UNDERCOVER_COAT", "URBAN_CARGO",
            'return name;', "getDefenseForType", "SoundEvents.ARMOR_EQUIP_LEATHER",
        ), "Undercover coat and cargo trouser armour material")
        require(witness_envelope_item, (
            "extends Item", "interactWithResident", "acceptWitnessEnvelope(player)",
            "item.huhumn.witness_envelope.tooltip", "Component.translatable",
        ), "Discreet envelope item interaction")
        require(body_accessory_layer, (
            "scarf_wrap", "tie_knot", "bracelet_band", "showScarf", "showTie",
            "setWristAccessoryVisibility", 'getChild("bracelet_band").visible = bracelet',
            'getChild("watch_band").visible = watch',
        ), "3D scarf, necktie, bracelet and cross-NPC wrist visibility reset")
        require(skin_texture, ("accessory==6", "accessory==7", "accessory==8"),
                "Scarf, necktie and bracelet skin details")
        require(portrait, ("appearance.bodyAccessoryVariant()==6", "appearance.bodyAccessoryVariant()==7",
                           "appearance.bodyAccessoryVariant()==8"),
                "Portrait accessory consistency with living NPCs")
        require(main_class, (
            "CIGARETTE", "CigaretteItem", "ITEMS_TAB", "output.accept(CIGARETTE.get())",
            "UNDERCOVER_JACKET", "URBAN_CARGO_TROUSERS", "WITNESS_ENVELOPE",
            "StreetGearArmorMaterial", "WitnessEnvelopeItem",
            "isWearingStreetDisguise(Player player)", "EquipmentSlot.HEAD", "EquipmentSlot.CHEST",
            "calculateIdentificationChance(witness, attacker, deceased)",
            "attackerToVictim > 12.0D",
            "chance = Math.min(0.10F, chance)",
            "COFFEE", "CoffeeItem", "PAPER_CUP", "CITY_PAPER_CUP", "PaperCupBlock",
            "CITY_NEWSPAPER", "CityNewspaperItem", "DeferredRegister<Block> BLOCKS", "BLOCKS.register(modBus)",
            "CITY_BENCH", "CITY_TRASH_BIN", "CITY_STREET_LAMP", "CITY_BUS_STOP_SIGN",
            "CITY_TRAFFIC_CONE", "CITY_MAILBOX", "CITY_FIRE_HYDRANT", "CITY_PARKING_METER",
            "CITY_FIRE_HYDRANT_ITEM", "CITY_PARKING_METER_ITEM", "CreativeModeTab.builder()",
        ), "All mod items and city blocks in dedicated tabs")
        require(appearance, (
            "OUTFIT_VARIANTS = 64", "random.nextInt(16)", "random.nextInt(64)",
            "outfit += 16", "outfit = 32 + wardrobe.nextInt(16)",
            "wardrobe.nextInt(8);", "headwearRoll < 4", "headwearRoll < 14",
            "headwearRoll < 17", "headwearRoll < 22", "else headwear = 0",
            "headwearVariant", "int bodyAccessoryVariant", "int accessoryRoll = wardrobe.nextInt(100)",
            "int lateHeadwearRoll = wardrobe.nextInt(100)", "headwear = 25 + wardrobe.nextInt(3)",
            "int lateWardrobeRoll = wardrobe.nextInt(100)", "outfit = 56 + wardrobe.nextInt(4)",
            "int lateTailoredRoll = wardrobe.nextInt(100)", "outfit = 60 + wardrobe.nextInt(4)",
            "int lateAccessoryRoll = wardrobe.nextInt(100)", "bodyAccessory = 3;", "bodyAccessory = 4;", "bodyAccessory = 5;",
            "accessoryRoll < 9", "accessoryRoll < 15",
            "int extendedStyleRoll = wardrobe.nextInt(100)", "extendedStyleRoll < 20",
            "outfit = 48 + wardrobe.nextInt(8)",
            "HEADWEAR_VARIANTS = 27", "int extendedHeadwearRoll = wardrobe.nextInt(100)",
            "extendedHeadwearRoll < 7", "headwear = 14 + wardrobe.nextInt(10)",
            "HAIR_STYLES = 18", "int extendedHairRoll = wardrobe.nextInt(100)",
            "extendedHairRoll < 24", "hair = 12 + wardrobe.nextInt(6)",
            "int extendedFaceRoll = wardrobe.nextInt(100)",
            "extendedFaceRoll < 30", "face = 10 + wardrobe.nextInt(6)",
        ), "64 seed-derived outfits and 27 deterministic headwear IDs")
        require(npc_hair_layer, (
            "beret_crown", "fedora_crown", "newsboy_crown", "ushanka_left_flap",
            "cowboy_crown", "trucker_mesh_back", "cycling_shell", "dock_beanie_cuff",
            "sports_visor_bill", "chef_toque_crown", "police_cap_crown",
            "gambler_crown", "gambler_feather_tip", "trilby_crown", "bowler_crown",
            "headwearStyle = entity.isPoliceOfficer() ? 24",
            "createHairLayer()", "createHeadwearLayer()",
            "LayerDefinition.create(mesh, 128, 128)",
            "NpcSkinTexture.getHeadwearTexture(entity)",
        ), "Separate 128x128 hair and headwear model atlases")
        headwear_reset = npc_hair_layer.find("for (String part : HEADWEAR_PARTS)")
        headwear_selection = npc_hair_layer.find('setHeadwearPart("baseball_bill"')
        if headwear_reset < 0 or headwear_selection < headwear_reset:
            raise ValueError("Optional 3D headwear parts must be hidden before one style is selected")
        headwear_parts_start = npc_hair_layer.find("HEADWEAR_PARTS")
        headwear_parts_end = npc_hair_layer.find("};", headwear_parts_start)
        headwear_parts_block = npc_hair_layer[headwear_parts_start:headwear_parts_end]
        # CubeListBuilder lays out each cube face using width + depth on U,
        # and height + depth on V. Hair and headwear each have a dedicated 128px atlas.
        headwear_boxes = re.findall(
            r'headwear\.addOrReplaceChild\("([^"]+)",\s*CubeListBuilder\.create\(\)\.texOffs\((\d+),\s*(\d+)\)\s*\.addBox\((?:[^,]+,\s*){3}([\d.]+)F,\s*([\d.]+)F,\s*([\d.]+)F',
            npc_hair_layer)
        if len(headwear_boxes) != 79:
            raise ValueError(f"Expected 79 headwear geometry parts, found {len(headwear_boxes)}")
        headwear_uv_extents = [
            (name, int(u) + 2 * (float(width) + float(depth)),
             int(v) + 2 * (float(height) + float(depth)))
            for name, u, v, width, height, depth in headwear_boxes
        ]
        if any(max_u > 128 or max_v > 128 for _, max_u, max_v in headwear_uv_extents):
            invalid = [item for item in headwear_uv_extents if item[1] > 128 or item[2] > 128]
            raise ValueError(f"Headwear UVs exceed the 128x128 atlas: {invalid}")
        if not any(max_u > 64 for _, max_u, _ in headwear_uv_extents):
            raise ValueError("Headwear UV overflow regression disappeared; verify the atlas split")
        hair_boxes = re.findall(
            r'hair\.addOrReplaceChild\("([^"]+)",\s*CubeListBuilder\.create\(\)\.texOffs\((\d+),\s*(\d+)\)\s*\.addBox\((?:[^,]+,\s*){3}([\d.]+)F,\s*([\d.]+)F,\s*([\d.]+)F',
            npc_hair_layer)
        if len(hair_boxes) != 56:
            raise ValueError(f"Expected 56 hair geometry parts, found {len(hair_boxes)}")
        for name, u, v, width, height, depth in hair_boxes:
            if int(u) + 2 * (float(width) + float(depth)) > 128 or int(v) + 2 * (float(height) + float(depth)) > 128:
                raise ValueError(f"Hair UVs exceed the 128x128 hair atlas: {name}")
        extended_hair_start = npc_hair_layer.find("EXTENDED_HAIR_PARTS")
        extended_hair_end = npc_hair_layer.find("};", extended_hair_start)
        extended_hair_names = re.findall(r'"([^"]+)"', npc_hair_layer[extended_hair_start:extended_hair_end])
        if len(extended_hair_names) != 47 or len(extended_hair_names) != len(set(extended_hair_names)):
            raise ValueError("Extended hair part list must contain 47 unique names")
        for part in extended_hair_names:
            if f'hair.addOrReplaceChild("{part}"' not in npc_hair_layer:
                raise ValueError(f"Extended hair part {part} has no model geometry")
        for part in (
            "beret_crown", "fedora_crown", "newsboy_crown", "ushanka_crown",
            "cowboy_crown", "trucker_crown", "cycling_shell", "dock_beanie_crown",
            "sports_visor_band", "chef_toque_crown", "police_cap_crown",
        ):
            if f'"{part}"' not in headwear_parts_block:
                raise ValueError(f"HEADWEAR_PARTS must reset {part} before selecting a hat")
        require(skin_texture, (
            "entity.getAppearance()", "NpcAppearance.OUTFIT_VARIANTS", "drawCivilianHeadwear", "drawTrouserDetails",
            "case 55 ->", "case 54 ->", "case 48 ->", "case 47 ->", "case 32 ->", "drawScarf",
            "EXTENDED_SHIRTS", "EXTENDED_PANTS", "drawExtendedOutfitFinishing",
            "drawLatestOutfitDetails", "drawLatestOutfitFinishing", "drawBodyAccessories",
            "case 60 ->", "case 61 ->", "case 62 ->", "case 63 ->",
            "HEADWEAR_COLORS", "EYE_COLORS", "HEADWEAR_CACHE", "getHeadwearTexture",
            "HAIR_CACHE", "getHairTexture", "createHairTexture", "HAIR_STYLES",
            "case 12 ->", "case 13 ->", "case 14 ->", "case 15 ->", "case 16 ->", "case 17 ->",
            "new NativeImage(128, 128, true)", "drawPoliceCapHeadwear", "rect128",
            "case 14 ->", "case 15 ->", "case 16 ->",
            "case 17 ->", "case 18 ->", "case 19 ->", "case 20 ->", "case 21 ->",
            "case 22 ->", "case 23 ->", "drawPoliceCapHeadwear", "drawHairOuterLayer",
            "drawFullBodyFinishing", "drawAllSideClothingTexture(img, renderAppearance, seed)",
            "ribbonPalette", "case 56 -> { // denim hoodie", "case 57 -> { // cardigan",
            "case 58 -> { // courier field jacket", "case 59 -> { // summer shirt",
            "limb(img,4,52,pantsMid)", "limb(img,52,52,shirtMid)",
            "drawCivilianHeadwear(img, appearance.headwearVariant(), seed)",
        ), "64 detailed all-side outfit styles, independent headwear palette and face details")
        require(coffee_item, (
            "UseAnim.DRINK", "MobEffects.MOVEMENT_SPEED", "20*25",
            "Huhumn.PAPER_CUP.get()", "item.huhumn.coffee.finished",
        ), "Takeaway coffee speed boost and empty cup by-product")
        require(newspaper_item, (
            "READ_COOLDOWN_TICKS=60", "level.getDayTime()/24_000L",
            "HEADLINE_COUNT=8", "item.huhumn.newspaper.headline.",
            "item.huhumn.newspaper.story.",
        ), "Reusable daily city newspaper")
        require(career, (
            'case "coffee"', 'case "newspaper"', "Huhumn.COFFEE.get()", "Huhumn.CITY_NEWSPAPER.get()",
        ), "Server-whitelisted urban supplies")
        require(entity, (
            "public NpcAppearance getAppearance()", "cachedAppearanceSeed",
            "cachedAppearance = null", "getAppearance().bodyType().widthScale()",
            "this.goalSelector.addGoal(9, new SmokingGoal())",
            "this.goalSelector.addGoal(10, new WaterAvoidingRandomStrollGoal",
            "this.goalSelector.addGoal(13, new RandomLookAroundGoal(this))",
            "return !HumanNpcEntity.this.isSmoking()",
            "Math.floorMod(getAppearanceSeed(), 100) < 14",
            "public boolean isSmoking()",
            "entityData.define(SMOKING, false)",
            "ParticleTypes.CAMPFIRE_COSY_SMOKE",
            "setItemSlot(EquipmentSlot.MAINHAND",
            "boolean wasSmoking = isSmoking()",
            "temporaryCigarette",
        ), "Deterministic ambient civilian smoking and save-safe hand restoration")
        require(smoking_item, (
            "FOCUS_TICKS = 160", "WEAKNESS_TICKS = 80", "tickAftertaste",
            "AFTERTASTE_TICKS_KEY", "MobEffects.MOVEMENT_SPEED", "MobEffects.WEAKNESS",
            "INHALE_TICKS = 20",
            "EXHALE_TICKS = 20",
            "getUseDuration(ItemStack stack)",
            "UseAnim.DRINK",
            "UseAnim.NONE",
            "onUseTick(Level level, LivingEntity entity",
            "releaseUsing(ItemStack stack",
            "finishUsingItem(ItemStack stack",
            "HuhumnExhaling",
            "0.25D + progress * 0.85D",
            "stack.shrink(1)",
            "ParticleTypes.CAMPFIRE_COSY_SMOKE",
            "serverLevel.sendParticles",
        ), "Cosmetic player cigarette use and server-synchronized smoke")
        if "level.addParticle(ParticleTypes.CAMPFIRE_COSY_SMOKE" in smoking_item:
            raise ValueError("Cigarette smoke must have one server-authoritative particle source")
        if "UseAnim.EAT" in smoking_item:
            raise ValueError("Cigarette must not use the eating animation or food particles")
        require(npc_model, ("entity.isSmoking()", "this.rightArm.xRot = -1.28F"),
                "NPC hand-to-face smoking pose")
        require(npc_renderer, (
            "new ItemInHandLayer<>(this, context.getItemInHandRenderer())",
            "new NpcBackpackLayer(this, context.bakeLayer(HuhumnClientEvents.NPC_BACKPACK_LAYER))",
        ), "NPC held-item and backpack rendering")
        require(client_events, (
            "NPC_BACKPACK_LAYER", "NpcBackpackLayer::createLayer",
            "CityCapArmorModel.LAYER_LOCATION", "CityCapArmorModel::createLayer",
            "GamblerHatArmorModel.LAYER_LOCATION", "GamblerHatArmorModel::createLayer",
        ), "Registered backpack, cap and gambler-hat model layers")
        require(city_cap_item, (
            "extends ArmorItem", "initializeClient", "IClientItemExtensions",
            "getHumanoidArmorModel", "CityCapArmorModel.LAYER_LOCATION",
        ), "Custom fitting city-cap armor model")
        require(city_cap_model, (
            "extends HumanoidModel<LivingEntity>", "LayerDefinition.create(mesh, 64, 32)",
            "crown", "visor_center", "visor_left", "visor_right", "visor_underlay",
            "top_button", "front_badge", "this.hat.visible = false",
        ), "Low-profile 3D city-cap crown and visor")
        require(gambler_hat_item, (
            "extends ArmorItem", "initializeClient", "getHumanoidArmorModel",
            "GamblerHatArmorModel.LAYER_LOCATION",
        ), "Player-wearable gambler hat item")
        require(gambler_hat_model, (
            "gambler_crown", "gambler_band", "gambler_brim", "gambler_clasp", "feather_tip",
            "texOffs(44, 0)", "texOffs(74, 0)", "LayerDefinition.create(mesh, 128, 64)",
            "addBox(-5.28F, -7.78F, -5.28F, 10.56F, 0.30F, 10.56F",
        ), "Dedicated 3D gambler hat player model with a continuous brim and disjoint UVs")
        require(npc_hair_layer, (
            '"gambler_brim"', 'texOffs(80, 48)', 'texOffs(80, 72)',
            '"glasses_left_top"', '"glasses_bridge"', '"earring_left"',
            "headwearStyle == 9 || headwearStyle == 10",
            "Math.floorMod(entity.getAppearanceSeed() >>> 24, 100) < 8",
        ), "NPC gambler brim, seed-stable 3D glasses and earrings")
        require(skin_texture, (
            "drawFaceAccessoryAtlas(image, eyewear, seed)",
            "rect128(img,80,48,32,16,ribbon)",
            "rect128(img,80,72,42,21,brim)",
            "int[] sclera = new int[]{242, 233, 216}",
            "int[] iris = EYE_COLORS[",
            "px(img, 9, 12, rgba(sclera, 255))",
            "px(img, 10, 12, rgba(iris, 255))",
            "px(img, 13, 12, rgba(iris, 255))",
            "px(img, 14, 12, rgba(sclera, 255))",
        ), "Two-pixel white-and-colour NPC eyes and disjoint headwear/accessory UVs")
        require(portrait, (
            "drawPortraitEye(img, 24, 25, iris, pupil, sclera)",
            "fill(img, x, y + 1, x + 6, y + 3, sclera)",
            "{38,56,48}", "Math.floorMod(seed>>>24,100)<8",
        ), "Consistent dossier eyes and jewellery variants follow the identity seed")

        if gambler_hat_model_json.get("textures", {}).get("layer0") != "huhumn:item/gambler_hat":
            raise ValueError("Gambler hat item model must point to its dedicated item texture")
        require(npc_backpack_layer, (
            "private static final float[][] TINTS", "entity.getAppearance()",
            "BACKPACK_PARTS", "for (String part : BACKPACK_PARTS)",
            "setVisible(part, false)", "accessory != 1 && accessory != 2",
            "entity.isPoliceOfficer()", "copyFrom(getParentModel().body)",
            "messenger_bag", "messenger_flap", "messenger_pocket",
            "crossbody_strap", "strap_slider", "PartPose.offsetAndRotation",
            "npc_backpack.png", "new CubeDeformation(0.06F)",
        ), "Deterministic, police-excluded 3D civilian backpack")
        backpack_reset = npc_backpack_layer.find("for (String part : BACKPACK_PARTS)")
        backpack_selection = npc_backpack_layer.find('setVisible("backpack", true)')
        messenger_selection = npc_backpack_layer.find('setVisible("messenger_bag", true)')
        if backpack_reset < 0 or min(backpack_selection, messenger_selection) < backpack_reset:
            raise ValueError("Optional bag parts must be hidden before one bag style is enabled")
        require(robbery_rewards, (
            "if (roll < 40)", "if (roll < 65)", "if (roll < 95)",
            "Items.GOLD_INGOT", "Reward.credits(6 + random.nextInt(13))",
        ), "Weighted server-side street robbery loot table")
        require(career, (
            "awardStreetRobberyCredits(ServerPlayer player, int requestedAmount)",
            'case "cigarette"', "new ItemStack(spec.item(), spec.count())",
            "awardRecyclingCredit(ServerPlayer player, long gameTime)", '"RecyclingDay"', '"RecyclingCount"',
            "final int dailyLimit = 5",
        ), "Wallet rewards, daily recycling limit and supplies purchases")
        require(supply_screen, (
            'new GearPurchasePacket("coffee")', 'new GearPurchasePacket("newspaper")',
            "COFFEE_PRICE=12", "NEWSPAPER_PRICE=5",
            "Huhumn.COFFEE.get()", "Huhumn.CITY_NEWSPAPER.get()", "gui.huhumn.supplies.buy",
        ), "Coffee and newspaper counter")
        if 'new GearPurchasePacket("cigarette")' in supply_screen or "Huhumn.CIGARETTE.get()" in supply_screen:
            raise ValueError("Cigarette purchase belongs to the main armory, not the supplies counter")
        require(gear_screen, (
            "new GearPurchasePacket(entry.id())", "updateButtons()",
            'new GearEntry("city_cap"', 'new GearEntry("cigarette"',
            "CareerProgression.progress(board.experience())",
            "graphics.renderItem(new ItemStack(entry.item())",
        ), "Main armory includes street cap and cigarettes")
        if "CIGARETTE_TAB" in main_class:
            raise ValueError("Cigarettes must not have a separate creative tab")
        require(career, (
            "claimDailyNewspaper(ServerPlayer player, long gameTime)",
            '"MailboxDay"', "Huhumn.CITY_NEWSPAPER.get()",
            "city.huhumn.mailbox.already_claimed", "city.huhumn.mailbox.inventory_full",
        ), "Persistent once-per-day mailbox delivery with safe full-inventory handling")
        require(city_block, (
            'kind == Kind.MAILBOX', 'CareerManager.claimDailyNewspaper(serverPlayer, level.getDayTime())',
            'city.huhumn.mailbox.empty_hand',
        ), "Usable city mailbox")

        require(city_block, (
            "Kind.TRASH_BIN", "Kind.BUS_STOP_SIGN", "Kind.FIRE_HYDRANT", "Kind.PARKING_METER",
            "Huhumn.PAPER_CUP.get()", "held.is(Items.PAPER)",
            "CareerManager.awardRecyclingCredit", "lightLevel(state -> 14)",
            "city.huhumn.bus_stop.day", "city.huhumn.bus_stop.night", "getShape", "rotateShape",
        ), "Functional city props and daily recycling reward")
        occupation = read("src/main/java/ru/huhumn/entity/NpcOccupation.java")
        require(occupation, (
            "fromOutfitVariant(int outfitVariant)",
            "case 60 -> MECHANIC", "case 61, 63 -> OFFICE_WORKER",
            "case 3, 23 -> CONSTRUCTION_WORKER",
            "case 9, 34 -> OFFICE_WORKER",
            "case 10, 22, 45 -> MECHANIC",
            "case 14, 37 -> CAFE_WORKER",
            "case 30 -> COURIER",
            "case 38 -> POSTAL_WORKER",
            "case 42 -> SECURITY_GUARD",
            "case 43 -> MEDICAL_WORKER",
            "case 44 -> PARK_RANGER",
            "case 48, 50, 55, 57 -> OFFICE_WORKER",
            "case 52, 58 -> COURIER",
            "case 59 -> CAFE_WORKER",
            "case 53 -> CONSTRUCTION_WORKER",
            "default -> RESIDENT",
        ), "Deterministic clothing-based resident occupations")
        require(career, (
            "NpcOccupation occupation()",
            "NpcOccupation.fromOutfitVariant(outfitVariant)",
        ), "Derived occupation accessor without packet fields")
        require(dossier, (
            "offer.occupation().translationKey()",
            "compactContentHeight()", "compactBehaviourHeight(contentWidth)",
            "drawCompactDetail(", "font.split(component",
            'case 47 -> "polo_jacket"',
            'case 32 -> "knit_sweater"',
            'case 48 -> "wool_overcoat"',
            'case 55 -> "smart_blazer"',
        ), "Full and compact occupation dossier with dynamic wrapping")
        require(dossier, (
            'case 47 -> "polo_jacket"', 'case 32 -> "knit_sweater"',
            'case 48 -> "wool_overcoat"', 'case 55 -> "smart_blazer"',
        ), "Dossier outfit names for new wardrobe variants")

        require(career, (
            "int headwearVariant, int appearanceSeed",
            "appearance.headwearVariant(), npc.getAppearanceSeed()",
        ), "Contract offers carry the exact deterministic appearance seed")
        require(board_packet, (
            "buffer.writeInt(offer.appearanceSeed())",
            "int outfitVariant = clamp(buffer.readVarInt(), 0, 63)",
            "int appearanceSeed = buffer.readInt()",
            "headwearVariant, appearanceSeed",
        ), "Contract packet serializes the portrait identity seed")
        require(main_class, ('private static final String PROTOCOL_VERSION = "12";',),
                "Portrait packet protocol compatibility")
        require(dossier, (
            "NpcPortraitTexture.getTexture(offer.appearanceSeed(), offer.female())",
            "drawPortrait(graphics, left + 18, cardTop + 4, 48)",
            "drawPortrait(graphics, left + 12, cardTop + 4, 32)",
            "int panelHeight = Math.min(360, this.height - 12)",
            "return 78;",
        ), "Responsive target portraits in the full and compact dossier")
        require(portrait, (
            "NpcAppearance.fromSeed(seed)", "new NativeImage(64, 64, true)",
            "drawHair(", "drawFace(", "drawHeadwear(", "drawClothing(",
            "style==60", "style==61", "style==62", "style==63",
            "appearance.bodyAccessoryVariant()==3", "appearance.bodyAccessoryVariant()==4",
            "appearance.bodyAccessoryVariant()==5",
            "MAX_CACHED_TEXTURES", "getTextureManager().release",
        ), "Deterministic pixel-art portrait generator and bounded texture cache")
        require(facial_hair, (
            "styleFor(int seed, boolean female)", "Math.floorMod(seed >>> 7, 100)",
            "SHORT_BOXED", "FULL_BEARD", "LIGHT_STUBBLE", "HEAVY_STUBBLE",
            "MOUSTACHE", "GOATEE", "VAN_DYKE", "drawSkin(", "drawPortrait(",
        ), "Shared deterministic facial-hair selector and live/portrait renderers")
        require(skin_texture, (
            "NpcFacialHair.drawSkin(img, seed, entity.isFemale(), hair)",
        ), "Live resident skin uses the shared facial-hair renderer")
        require(portrait, (
            "NpcFacialHair.drawPortrait(img, seed, female, hair)",
        ), "Dossier portrait uses the same facial-hair identity roll")
        if "beardRoll" in skin_texture or "int beard=" in portrait:
            raise ValueError("Duplicate legacy beard rendering must be removed from both renderers")

        if 'modId="tacz"' in mods_toml or 'modId="visceral"' in mods_toml:
            raise ValueError("TaCZ and Visceral must remain optional compatibility mods")

        for key in ("gui.huhumn.dossier.bonus_short",):
            if key not in ru or key not in en:
                raise ValueError(f"Missing responsive dossier localization: {key}")

        require(city_bench, (
            "LEFT_CONNECTED", "RIGHT_CONNECTED", "builder.add(FACING, LEFT_CONNECTED, RIGHT_CONNECTED)",
        ), "Connected bench blockstate model")
        require(bench_seat, (
            "extends Entity", "shouldBeSaved", "NetworkHooks.getEntitySpawningPacket",
        ), "Temporary invisible bench passenger anchor")
        require(city_block, (
            "BenchSeatEntity", "serverPlayer.startRiding(seat, true)",
            "pos.getY() + 0.42D", "Shapes.box(0.0D, .375D, .20D, 1.0D, .50D, .80D)",
            "LEFT_CONNECTED", "RIGHT_CONNECTED", "isMatchingBench",
            "interaction.huhumn.bench_occupied",
        ), "Lowered bench seat anchor and seamless connected seat shape")
        require(paper_cup_block, (
            "class PaperCupBlock extends Block", "private static final VoxelShape SHAPE",
            "box(5, 1, 5, 11, 2, 11)", "box(4, 7, 4, 12, 8, 12)",
            "getShape", "noOcclusion()",
        ), "Reduced-size placeable empty takeaway cup")
        require(client_keys, (
            "NPC_HAIR_LAYER", "NpcHairLayer::createHairLayer",
            "NPC_HEADWEAR_LAYER", "NpcHairLayer::createHeadwearLayer",
            "BenchSeatRenderer::new",
        ), "Registered independent 128x128 hair and headwear model atlases")
        require(npc_renderer, (
            "new NpcHairLayer(this,",
            "context.bakeLayer(HuhumnClientEvents.NPC_HAIR_LAYER)",
            "context.bakeLayer(HuhumnClientEvents.NPC_HEADWEAR_LAYER)",
        ), "3D civilian hair and headwear attached to the player model")
        require(skin_texture, (
            "Subtle cheek/jaw shading", "{28,24,21}", "{43,69,98}",
            "HEADWEAR_COLORS", "EYE_COLORS", "drawHairOuterLayer",
            "drawFullBodyFinishing", "drawAllSideClothingTexture(img, renderAppearance, seed)",
            "ribbonPalette", "case 56 -> { // denim hoodie", "case 57 -> { // cardigan",
            "case 58 -> { // courier field jacket", "case 59 -> { // summer shirt",
            "limb(img,4,52,pantsMid)", "limb(img,52,52,shirtMid)",
            "drawCivilianHeadwear(img, appearance.headwearVariant(), seed)",
        ), "All-side skin, hair and clothing UVs, independent hat palette, eyes and beard details")
        require(npc_hair_layer, (
            "entity.getAppearance()", "PONYTAIL_PARTS", "BUN_PARTS", "CURL_PARTS",
            "BRAID_PARTS", "BOB_PARTS", "CROP_PARTS",
            "EXTENDED_HAIR_PARTS", "setHairPart(part, false)",
            "ponytail_knot", "ponytail_lower", "bun_core", "afro_base",
            "afro_curl_front_left", "braid_left_middle", "braid_right_lower",
            "bob_back", "spike_front_center", "getHairTexture(entity)",
            "HEADWEAR_PARTS", "baseball_bill", "snapback_bill", "flatcap_peak",
            "bucket_front", "hardhat_front", "sunhat_front",
            "beanie_pompom", "headphones_left", "headwear.render",
            "texOffs(8, 0)", "setVisible(\"cap\", false)",
            "headwearStyle = entity.isPoliceOfficer() ? 24 : appearance.headwearVariant()",
            "police_cap_peak", "police_cap_badge", "fedora_brim", "cowboy_brim", "bowler_brim",
            "cycling_vent_center", "chef_toque_pleat_left",
        ), "Separate 3D hats, brims, pom-pom, headphone pads and skin-safe hair locks")
        require(skin_texture, (
            "boolean policeOfficer", "if (policeOfficer)",
            "drawHairOuterLayer(img, hair, appearance.hairStyle())",
        ), "Police uniform cap cannot inherit a civilian headwear mesh or colour")
        require(gunfire, (
            "MAX_HEARD_DISTANCE = 40.0D", "THROUGH_WALL_DISTANCE = 24.0D",
            "MAX_REACTING_CIVILIANS = 32", "SHOOTER_SCAN_COOLDOWN_TICKS = 2L",
        ), "Reliable nearby civilian gunfire scans")
        require(entity, (
            "lastGunfireReactionGameTime < 24L", "panicFleeUntilGameTime = now + 180L",
            "panicSprint = true;",
        ), "Consistent sprinting reactions to TaCZ gunfire")
        require(entity, (
            "public void witnessNpcDeath(HumanNpcEntity deceased, Player attacker, boolean maySpeak)",
            "panicFleeUntilGameTime = now + 140L + random.nextInt(61)",
            "panicEscapeSpeed = 1.52D + random.nextDouble() * 0.24D",
            "if (!isPoliceOfficer())",
            "class PanicFleeGoal extends Goal",
        ), "Every civilian personality flees from a nearby fatality instead of freezing/fighting")
        death_body = entity[entity.index("public void witnessNpcDeath"):entity.index("private void broadcastCrimeReaction")]
        if "interventionChance" in death_body or "case BOLD" in death_body:
            raise ValueError("Civilian death reaction must never let Bold/Calm/Curious residents start a fight")
        require(main_class, (
            "inflate(22.0D)", "witnesses.size() > 64",
            "witness.witnessNpcDeath(deceased, identifiedAttacker, maySpeak)",
            "witness.hasLineOfSight(deceased)",
            "boolean sceneObservedByCivilian = false;",
            'PoliceManager.reportUnidentifiedCrime(level, deceased.position(), "murder", sceneWitnesses);',
        ), "Crowd-wide fatality reactions, direct identification and anonymous scene reports")
        require(police, (
            "UNIDENTIFIED_SCENE_COOLDOWN_TICKS = 1200L",
            "MAX_TRACKED_UNIDENTIFIED_AREAS = 256",
            "LAST_UNIDENTIFIED_REPORT_BY_AREA",
            "reportUnidentifiedCrime(ServerLevel level, Vec3 scene, String crimeType)",
            "officer.getNavigation().moveTo(origin.x, origin.y, origin.z, 1.05D);",
        ), "Bounded, suspect-free police scene investigations")
        require(ru, ("event.huhumn.police_investigating",), "Russian unidentified-scene police response")
        require(en, ("event.huhumn.police_investigating",), "English unidentified-scene police response")

        cigarette_model = json.loads(read("src/main/resources/assets/huhumn/models/item/cigarette.json"))
        if cigarette_model.get("parent") != "minecraft:block/block" or not cigarette_model.get("elements"):
            raise ValueError("Cigarette item must have a 3D cuboid model")
        cigarette_element = cigarette_model["elements"][0]
        if cigarette_element.get("from") != [1, 7, 7] or cigarette_element.get("to") != [15, 9, 9]:
            raise ValueError("Cigarette model must remain a slim, 14-pixel 3D stick")
        cigarette_texture = read_bytes("src/main/resources/assets/huhumn/textures/item/cigarette.png")
        if len(cigarette_texture) < 24 or (
            int.from_bytes(cigarette_texture[16:20], "big"),
            int.from_bytes(cigarette_texture[20:24], "big")
        ) != (16, 16):
            raise ValueError("Cigarette stick texture must be a complete 16x16 PNG")

        cup_model = json.loads(read("src/main/resources/assets/huhumn/models/block/paper_cup.json"))
        if cup_model.get("parent") != "block/block" or len(cup_model.get("elements", [])) < 5:
            raise ValueError("Empty paper cup must have a small open 3D block model")
        if any(max(element["to"]) > 12 for element in cup_model["elements"]):
            raise ValueError("Paper cup must remain within its reduced 8x8 footprint")
        if max(element["to"][1] for element in cup_model["elements"]) > 8:
            raise ValueError("Paper cup must remain shorter than half a block")

        for bench_model_name in ("city_bench", "city_bench_left", "city_bench_right", "city_bench_middle"):
            bench_model = json.loads(read(f"src/main/resources/assets/huhumn/models/block/{bench_model_name}.json"))
            for board in bench_model.get("elements", [])[:3]:
                if board.get("from", [None])[0] != 0 or board.get("to", [None])[0] != 16:
                    raise ValueError(f"{bench_model_name} must extend bench boards to both block edges")

        require(age_group, ("YOUNG_ADULT", "MIDDLE_AGED", "SENIOR",
                             "heightScaleFromSeed", "greyHairBlend", "tintHair"),
                "Seed-stable age, hair and height profiles")
        require(entity, ("NpcAgeGroup.heightScaleFromSeed(getAppearanceSeed())",
                         '"HeightProfileVersion"', "class CorpseDiscoveryGoal extends Goal",
                         "isSanitationWorker()", "witnessCorpseFound(target)"),
                "Legacy resident height migration and corpse discovery/cleaner AI")
        require(corpse, ("DEFAULT_LIFETIME_TICKS = 6000", "hasBeenDiscoveredBy",
                         "markDiscoveredBy", "claimPublicNotice", "tryClaimCleanup",
                         "CorpseLifetimeTicks"),
                "Saved body lifetime, discovery memory and one-worker cleanup claim")
        require(witness_envelope_item, (
            "interaction.huhumn.witness_envelope_accepted", "interaction.huhumn.witness_envelope_refused",
            "stack.shrink(1)", "player.getAbilities().instabuild",
        ), "Envelope consumes only after success and supports creative mode")
        require(entity, (
            "heldItem.is(Huhumn.WITNESS_ENVELOPE.get())",
            "WitnessEnvelopeItem.interactWithResident(heldItem, player, this)",
            "acceptWitnessEnvelope(Player player)", "memory.recognizedPlayer",
            "memory.lastWitnessedCrimeWasRumor", "currentSuspicion - 22", "memory.trust + 10",
        ), "Envelope can only soften a second-hand murder rumour")
        require(corpse_model, ("Mth.HALF_PI", "rightArm.xRot", "leftLeg.xRot"), "Prone corpse model")
        require(corpse_renderer, ("NpcSkinTexture.getTexture(entity)", "HUMAN_NPC_SLIM_LAYER",
                                  "HumanCorpseModel"), "Seed-matched body renderer")
        require(main_class, ("calculateIdentificationChance", "attackerToVictim > 12.0D",
                             "witnessDistance > 24.0D", "if (isWearingStreetDisguise(attacker))",
                             "chance *= hood ? 0.035F : 0.05F", "if (attacker.isCrouching())",
                             "chance *= 0.62F", "body.markDiscoveredBy(witness.getUUID())",
                             "HUMAN_CORPSE.get().create(level)"),
                "Distance/light/disguise-aware murder witnesses and persistent body spawn")
        require(ru, ("event.huhumn.corpse_found_1", "event.huhumn.body_removed",
                     "event.huhumn.death_accuse_4", "interaction.huhumn.witness_envelope_accepted",
                     "interaction.huhumn.witness_envelope_refused", "item.huhumn.undercover_jacket",
                     "item.huhumn.cargo_trousers", "item.huhumn.witness_envelope",
                     "gui.huhumn.gear.description.undercover_jacket",
                     "gui.huhumn.gear.description.cargo_trousers",
                     "gui.huhumn.gear.description.witness_envelope"), "Russian gear and witness translations")
        require(en, ("event.huhumn.corpse_found_1", "event.huhumn.body_removed",
                     "event.huhumn.death_accuse_4", "interaction.huhumn.witness_envelope_accepted",
                     "interaction.huhumn.witness_envelope_refused", "item.huhumn.undercover_jacket",
                     "item.huhumn.cargo_trousers", "item.huhumn.witness_envelope",
                     "gui.huhumn.gear.description.undercover_jacket",
                     "gui.huhumn.gear.description.cargo_trousers",
                     "gui.huhumn.gear.description.witness_envelope"), "English gear and witness translations")

        require(main_class, (
            "calculateIdentificationChance(HumanNpcEntity witness, Player attacker",
            "attackerToVictim > 12.0D",
            "witnessDistance > 24.0D",
            "chance = Math.min(0.10F, chance)",
            "body.markDiscoveredBy(witness.getUUID())",
            "if (body != null && seesVictim && !witness.isSanitationWorker())",
            "HUMAN_CORPSE.get().create(level)",
        ), "Distance/light/headwear-aware witnesses and visible corpse memory")
        require(corpse, (
            "DEFAULT_LIFETIME_TICKS = 6000", "claimPublicNotice",
            "tryClaimCleanup", "CorpseLifetimeTicks",
        ), "Persistent resident body and bounded cleanup claims")
        require(corpse_renderer, (
            "NpcSkinTexture.getTexture(entity)", "HUMAN_NPC_SLIM_LAYER",
            "HumanCorpseModel",
        ), "Seed-matched body renderer with classic/slim model support")

        print(
            "Career validation OK: persistent suspicion, cross-dimension contract UUIDs, "
            "six deterministic routines, bounded daily POI destinations, XP ranks, tactical armory, "
            "ambient smoking, weighted street robbery rewards, supplies shop, "
            "64 civilian wardrobe styles, 27 headwear IDs, richer material grain, eight urban props and daily recycling, "
            "surrender reactions, rank perks, medical kit and adrenaline injector, "
            "server-authoritative gear purchases, responsive dossier scroll, "
            f"{len(packet_ids)} unique network IDs (protocol 12), "
            f"{len(ru)} matching RU/EN translations; independent 128x128 hair and headwear atlases, "
            "plus one shared eight-profile facial-hair renderer for live skins and dossier portraits."
        )
        return 0
    except (OSError, ValueError, json.JSONDecodeError) as error:
        print(f"Career validation failed: {error}", file=sys.stderr)
        return 1


if __name__ == "__main__":
    raise SystemExit(main())
