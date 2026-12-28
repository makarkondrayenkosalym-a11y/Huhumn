package ru.huhumn.entity;

/**
 * Lightweight, persistent personality archetypes used to vary everyday NPC behaviour.
 * IDs are stored in entity NBT and synchronized to clients through entity data.
 *
 * Keep enum order stable: the ordinal is part of existing resident identity data.
 */
public enum NpcPersonality {
    CALM(0.205D, false, 0.48D, 12),
    FRIENDLY(0.235D, true, 0.82D, 52),
    NERVOUS(0.255D, true, 0.30D, -32),
    BOLD(0.265D, false, 0.64D, 18),
    LAZY(0.175D, false, 0.24D, 30),
    CURIOUS(0.245D, true, 0.76D, 42);

    private final double movementSpeed;
    private final boolean avoidsMonsters;
    private final double conversationChance;
    private final int conversationDurationBonus;

    NpcPersonality(double movementSpeed, boolean avoidsMonsters,
                   double conversationChance, int conversationDurationBonus) {
        this.movementSpeed = movementSpeed;
        this.avoidsMonsters = avoidsMonsters;
        this.conversationChance = conversationChance;
        this.conversationDurationBonus = conversationDurationBonus;
    }

    public double movementSpeed() {
        return movementSpeed;
    }

    public boolean avoidsMonsters() {
        return avoidsMonsters;
    }

    /** Probability that this resident will try to start a conversation when a search window opens. */
    public double conversationChance() {
        return conversationChance;
    }

    /** Personality contribution to the shared conversation length, in game ticks. */
    public int conversationDurationBonus() {
        return conversationDurationBonus;
    }

    public static NpcPersonality byId(int id) {
        NpcPersonality[] values = values();
        return values[Math.floorMod(id, values.length)];
    }
}
