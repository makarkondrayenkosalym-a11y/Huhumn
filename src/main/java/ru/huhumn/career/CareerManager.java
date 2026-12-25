package ru.huhumn.career;

import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.Tag;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.player.Player;
import ru.huhumn.entity.HumanNpcEntity;
import ru.huhumn.entity.NpcPersonality;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.UUID;

/**
 * Server-authoritative player career and contract state.
 * All rewards and completion checks are performed here, never trusted from the client.
 */
public final class CareerManager {
    private static final String ROOT_KEY = "HuhumnCareer";
    private static final String ACTIVE_TARGET = "ActiveTarget";
    private static final String ACTIVE_DIMENSION = "ActiveDimension";
    private static final String ACTIVE_REWARD = "ActiveReward";
    private static final String ACTIVE_NAME = "ActiveName";
    private static final double BOARD_RADIUS = 96.0D;
    private static final int MAX_OFFERS = 4;

    private CareerManager() {}

    public record Offer(UUID id, String name, int personality, int distance, int reward) {}
    public record Board(List<Offer> offers, UUID activeTarget, String activeName,
                        int experience, int credits, int completed, int ghost,
                        int clean, int exposed, int failed) {}

    public static Board createBoard(ServerPlayer player) {
        ServerLevel level = player.serverLevel();
        CompoundTag data = getData(player);
        List<HumanNpcEntity> candidates = level.getEntitiesOfClass(
                HumanNpcEntity.class,
                player.getBoundingBox().inflate(BOARD_RADIUS),
                npc -> npc.isAlive() && !npc.isPoliceOfficer()
                        && npc.distanceToSqr(player) <= BOARD_RADIUS * BOARD_RADIUS
        );
        candidates.sort(Comparator.comparingDouble(player::distanceToSqr));

        List<Offer> offers = new ArrayList<>();
        for (HumanNpcEntity npc : candidates) {
            if (offers.size() >= MAX_OFFERS) break;
            int distance = Math.max(1, Math.round(player.distanceTo(npc)));
            int variation = Math.floorMod(npc.getUUID().hashCode() ^ player.getUUID().hashCode(), 56);
            int personalityBonus = npc.getPersonality() == NpcPersonality.BOLD ? 25 : 0;
            int reward = 100 + Math.round(distance * 1.25F) + variation + personalityBonus;
            offers.add(new Offer(npc.getUUID(), npc.getNpcName(),
                    npc.getPersonality().ordinal(), distance, reward));
        }

        UUID active = data.hasUUID(ACTIVE_TARGET) ? data.getUUID(ACTIVE_TARGET) : null;
        return new Board(offers, active, data.getString(ACTIVE_NAME),
                data.getInt("Experience"), data.getInt("Credits"),
                data.getInt("Completed"), data.getInt("Ghost"),
                data.getInt("Clean"), data.getInt("Exposed"), data.getInt("Failed"));
    }

    public static boolean accept(ServerPlayer player, UUID targetId) {
        CompoundTag data = getData(player);
        if (data.hasUUID(ACTIVE_TARGET)) {
            player.sendSystemMessage(Component.translatable("career.huhumn.already_active"));
            return false;
        }

        if (!(player.serverLevel().getEntity(targetId) instanceof HumanNpcEntity target)
                || !target.isAlive() || target.isPoliceOfficer()
                || player.distanceToSqr(target) > BOARD_RADIUS * BOARD_RADIUS) {
            player.sendSystemMessage(Component.translatable("career.huhumn.target_unavailable"));
            return false;
        }

        int distance = Math.max(1, Math.round(player.distanceTo(target)));
        int variation = Math.floorMod(target.getUUID().hashCode() ^ player.getUUID().hashCode(), 56);
        int personalityBonus = target.getPersonality() == NpcPersonality.BOLD ? 25 : 0;
        int reward = 100 + Math.round(distance * 1.25F) + variation + personalityBonus;

        data.putUUID(ACTIVE_TARGET, target.getUUID());
        data.putString(ACTIVE_DIMENSION, player.serverLevel().dimension().location().toString());
        data.putInt(ACTIVE_REWARD, reward);
        data.putString(ACTIVE_NAME, target.getNpcName());
        data.putLong("AcceptedAt", player.serverLevel().getGameTime());
        player.sendSystemMessage(Component.translatable("career.huhumn.accepted", target.getNpcName(), reward));
        return true;
    }

    /**
     * Called from the normal NPC death event. The target's own death is never cancelled or replaced,
     * so other mods (including Visceral) retain their ordinary death/ragdoll lifecycle.
     */
    public static void onTargetDeath(ServerLevel level, HumanNpcEntity deceased, Player attacker) {
        String dimension = level.dimension().location().toString();
        for (ServerPlayer player : level.players()) {
            CompoundTag data = getData(player);
            if (!data.hasUUID(ACTIVE_TARGET)
                    || !data.getUUID(ACTIVE_TARGET).equals(deceased.getUUID())
                    || !dimension.equals(data.getString(ACTIVE_DIMENSION))) {
                continue;
            }

            if (attacker == null || !attacker.getUUID().equals(player.getUUID())) {
                data.putInt("Failed", data.getInt("Failed") + 1);
                clearActive(data);
                player.sendSystemMessage(Component.translatable(
                        "career.huhumn.failed", deceased.getNpcName()));
                continue;
            }

            List<HumanNpcEntity> observers = level.getEntitiesOfClass(
                    HumanNpcEntity.class,
                    deceased.getBoundingBox().inflate(18.0D),
                    witness -> witness != deceased && witness.isAlive()
                            && witness.distanceToSqr(deceased) <= 324.0D
                            && witness.hasLineOfSight(deceased)
            );
            boolean identified = observers.stream().anyMatch(witness -> witness.hasLineOfSight(attacker));
            String grade;
            int reward = data.getInt(ACTIVE_REWARD);
            int xp;
            if (identified) {
                grade = "exposed";
                reward = Math.max(20, reward / 2);
                xp = 15;
                data.putInt("Exposed", data.getInt("Exposed") + 1);
            } else if (!observers.isEmpty()) {
                grade = "clean";
                xp = 30;
                data.putInt("Clean", data.getInt("Clean") + 1);
            } else {
                grade = "ghost";
                reward += 50;
                xp = 45;
                data.putInt("Ghost", data.getInt("Ghost") + 1);
            }

            data.putInt("Completed", data.getInt("Completed") + 1);
            data.putInt("Credits", data.getInt("Credits") + reward);
            data.putInt("Experience", data.getInt("Experience") + xp);
            clearActive(data);
            player.sendSystemMessage(Component.translatable(
                    "career.huhumn.completed." + grade, deceased.getNpcName(), reward, xp));
        }
    }

    /** Copies career progress to the replacement player after death/respawn. */
    public static void copyOnClone(Player original, Player replacement) {
        CompoundTag oldRoot = original.getPersistentData();
        if (oldRoot.contains(ROOT_KEY, Tag.TAG_COMPOUND)) {
            replacement.getPersistentData().put(ROOT_KEY, oldRoot.getCompound(ROOT_KEY).copy());
        }
    }

    private static CompoundTag getData(ServerPlayer player) {
        CompoundTag root = player.getPersistentData();
        if (!root.contains(ROOT_KEY, Tag.TAG_COMPOUND)) {
            root.put(ROOT_KEY, new CompoundTag());
        }
        return root.getCompound(ROOT_KEY);
    }

    private static void clearActive(CompoundTag data) {
        data.remove(ACTIVE_TARGET);
        data.remove(ACTIVE_DIMENSION);
        data.remove(ACTIVE_REWARD);
        data.remove(ACTIVE_NAME);
        data.remove("AcceptedAt");
    }
}
