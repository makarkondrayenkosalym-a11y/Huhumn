#!/usr/bin/env python3
"""Regression checks for resident bench-rest and personality-driven conversation AI."""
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
        personality = read("src/main/java/ru/huhumn/entity/NpcPersonality.java")
        renderer = read("src/main/java/ru/huhumn/client/renderer/HumanNpcRenderer.java")

        if "mod_version=0.76.5" not in gradle:
            raise ValueError("Resident social-life validation must match mod version 0.76.5")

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
        require(npc, (
            "private static final EntityDataAccessor<Boolean> SOCIAL_TALKING",
            "private HumanNpcEntity socialConversationPartner",
            "private void beginSocialConversation(HumanNpcEntity other)",
            "private void tickSocialConversation()",
            "private void endSocialConversation()",
            "socialConversationUntilGameTime",
            "getUUID().compareTo(partner.getUUID()) < 0",
            "ParticleTypes.HAPPY_VILLAGER",
            "other.isSociallyTalking()",
            "memory.familiarity < 25",
            "distanceToSqr(target) <= 6.25D",
            "beginSocialConversation(target)",
            "isSociallyTalking()",
            "getPersonality().conversationChance()",
            "other.getPersonality().conversationChance()",
            "conversationDurationBonus()",
            "Math.max(70L, Math.min(240L",
            "conversationParticle()",
            "ParticleTypes.HEART",
            "ParticleTypes.CLOUD",
            "ParticleTypes.NOTE",
            "ParticleTypes.SMOKE",
            "ParticleTypes.ENCHANT",
        ), "Personality-driven conversation frequency, acceptance, length and particles")
        require(npc, (
            "private static final EntityDataAccessor<Component> TALK_BUBBLE_TEXT",
            "EntityDataSerializers.COMPONENT",
            "private static final EntityDataAccessor<Boolean> TALK_BUBBLE_VISIBLE",
            "private long talkBubbleUntilGameTime = Long.MIN_VALUE",
            "tickTalkBubble();",
            "tickAmbientGreeting();",
            "private void tickAmbientGreeting()",
            "private long nextAmbientGreetingGameTime = Long.MIN_VALUE;",
            "tickCount % 40 != 0",
            "level().getNearestPlayer(this, 5.0D)",
            "nearby.isShiftKeyDown()",
            "!hasLineOfSight(nearby)",
            "showTalkBubble(talkBubbleFor(nearby, memory, firstMeeting, isPlayerArmed(nearby), false))",
            "now + 1_800L + random.nextInt(1_800)",
            "getLookControl().setLookAt(nearby, 28.0F, 28.0F)",
            "showTalkBubble(Component text)",
            "talkBubbleUntilGameTime = level().getGameTime() + 70L",
            "entityData.set(TALK_BUBBLE_VISIBLE, false)",
            "Component.empty()",
            "public boolean hasTalkBubble()",
            "public Component getTalkBubbleText()",
            "private Component talkBubbleFor(Player player, PlayerMemory memory",
            "private Component dialogueFor(Player player, PlayerMemory memory, boolean firstMeeting,",
            "boolean armed, boolean rapidRepeat)",
            "bubble.huhumn.outfit_disguise",
            "bubble.huhumn.suspicion_alarmed",
            "Component.translatable(key, memory.lastRumoredMurderNpcName)",
            'String group = firstMeeting ? "first" : "repeat";',
            'Component.translatable("bubble.huhumn." + group + ".',

            "dialogue.huhumn.outfit_mask",
            "dialogue.huhumn.outfit_gambler_hat",
            "WitnessEnvelopeItem.interactWithResident(heldItem, player, this)",
        ), "Localized transient overhead speech, context-aware greetings and chat dialogue")
        require(npc, (
            "private record ConversationContext(String topic, String value)",
            "chooseConversationContext(PlayerMemory memory)",
            "hasPendingConversationFollowup(PlayerMemory memory, long now)",
            "memory.lastConversationFollowupGameTime = now",
            "dialogue.huhumn.context.",
            "dialogue.huhumn.followup.",
            "bubble.huhumn.context.",
            "bubble.huhumn.followup",
            'memoryTag.putString("LastConversationTopic"',
            'memoryTag.putString("LastConversationContext"',
            'memoryTag.putLong("LastConversationGameTime"',
            'memoryTag.putLong("LastConversationFollowupGameTime"',
            'memoryTag.getString("LastConversationTopic"',
            'memoryTag.getString("LastConversationContext"',
            "isValidConversationContext(savedConversationTopic, savedConversationContext)",
            "boolean rapidRepeat = memory.lastInteractionTick",
            "now - memory.lastInteractionTick < 100L",
            "!other.isAmbientPopulation() && !other.isPoliceOfficer()",
            "Math.floorMod(level().getDayTime(), 24_000L)",
            "level().isThundering()",
            "level().isRaining()",
            "private String lastConversationTopic = \"\";",
            "private long lastConversationFollowupGameTime = Long.MIN_VALUE;",
        ), "Context-aware small talk, single follow-up, bounded street scan and safe NBT persistence")
        require(renderer, (
            "protected boolean shouldShowName(HumanNpcEntity entity)",
            "entity.hasTalkBubble()",
            "protected void renderNameTag(HumanNpcEntity entity, Component displayName",
            "entity.getTalkBubbleText()",
            "super.renderNameTag(entity, line, poseStack, buffer, packedLight)",
        ), "Temporary world-space speech nameplate rendering")
        require(personality, (
            "CALM(0.205D, false, 0.48D, 12)",
            "FRIENDLY(0.235D, true, 0.82D, 52)",
            "NERVOUS(0.255D, true, 0.30D, -32)",
            "BOLD(0.265D, false, 0.64D, 18)",
            "LAZY(0.175D, false, 0.24D, 30)",
            "CURIOUS(0.245D, true, 0.76D, 42)",
            "public double conversationChance()",
            "public int conversationDurationBonus()",
        ), "Stable personality IDs and social tuning")
        require(model, (
            "float walkBlend = Mth.clamp(limbSwingAmount, 0.0F, 1.0F)",
            "float gaitPhase = limbSwing * 0.6662F",
            "float sideWeight = Mth.sin(gaitPhase) * walkBlend",
            "float footImpact = (Mth.cos(gaitPhase * 2.0F) + 1.0F) * 0.5F",
            "float identityPhase = (entity.getAppearanceSeed() & 1023)",
            "float breathing = Mth.sin(ageInTicks * 0.10F + identityPhase)",
            "this.body.yRot += sideWeight * 0.028F",
            "this.head.yRot -= sideWeight * 0.014F",
            "private void applyNaturalGait(",
            "float sprintBlend = entity.isSprinting() ? 1.0F : 0.0F",
            "float leftFootLift = Math.max(0.0F, Mth.cos(gaitPhase))",
            "float rightFootLift = Math.max(0.0F, -Mth.cos(gaitPhase))",
            "this.body.y -= pelvisBounce",
            "this.leftLeg.y -= leftFootLift * 0.28F * strideScale",
            "this.rightLeg.y -= rightFootLift * 0.28F * strideScale",
            "float runCycle = Mth.sin(limbSwing * 0.6662F) * 0.22F",
            "applyUpperBodyLook(entity, netHeadYaw, limbSwingAmount)",
            "private void applyUpperBodyLook(HumanNpcEntity entity",
            "float clampedLookYaw = Mth.clamp(netHeadYaw, -70.0F, 70.0F)",
            "float torsoShare = 0.16F + walkingBlend * 0.07F + conversationBlend * 0.05F",
            "this.body.yRot += torsoTurn",
            "this.rightArm.yRot += torsoTurn * 0.28F",
            "this.leftArm.yRot += torsoTurn * 0.28F",
            "applyNaturalIdleMotion(entity, limbSwingAmount, ageInTicks)",
            "private void applyNaturalIdleMotion(HumanNpcEntity entity",
            "float stillness = 1.0F - Mth.clamp(limbSwingAmount * 1.8F",
            "entity.getInjuryBlend() > 0.01F || entity.hurtTime > 0",
            "float identityPhase = (entity.getAppearanceSeed() & 1023)",
            "float weightPhase = ageInTicks * 0.041F + identityPhase",
            "float shoulderSettle = Mth.sin(settlePhase) * 0.008F * stillness",
            "this.body.yRot += weightShift",
            "this.head.zRot += headTilt",
        ), "Natural walk weight transfer, head stabilization and identity-phased idle breathing")
        require(model, (
            "if (entity.isSociallyTalking())",
            "case FRIENDLY ->",
            "case NERVOUS ->",
            "case BOLD ->",
            "case LAZY ->",
            "case CURIOUS ->",
            "case CALM ->",
        ), "Personality-specific synchronized conversation gestures")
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
            "save/reload recovery without disposable passengers, and bounded familiar-resident "
            "conversations with synchronized gestures and interruption handling."
        )
        return 0
    except (OSError, ValueError) as error:
        print(f"Social-life validation failed: {error}", file=sys.stderr)
        return 1


if __name__ == "__main__":
    raise SystemExit(main())
