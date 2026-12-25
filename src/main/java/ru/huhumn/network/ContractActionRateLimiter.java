package ru.huhumn.network;

import net.minecraft.server.level.ServerPlayer;

/** Small server-side guard for repeated contract action packets from one player. */
public final class ContractActionRateLimiter {
    private static final String LAST_ACTION_TICK_KEY = "HuhumnLastContractActionPacketTick";
    private static final long ACTION_COOLDOWN_TICKS = 5L;

    private ContractActionRateLimiter() {
    }

    public static boolean allow(ServerPlayer player) {
        if (player == null) return false;
        long now = player.serverLevel().getGameTime();
        var data = player.getPersistentData();
        if (data.contains(LAST_ACTION_TICK_KEY)) {
            long lastAction = data.getLong(LAST_ACTION_TICK_KEY);
            if (now >= lastAction && now - lastAction < ACTION_COOLDOWN_TICKS) {
                return false;
            }
        }
        data.putLong(LAST_ACTION_TICK_KEY, now);
        return true;
    }
}
