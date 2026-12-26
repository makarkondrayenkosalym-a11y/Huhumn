package ru.huhumn.entity;

/**
 * Lightweight, persistent personality archetypes used to vary everyday NPC behaviour.
 * IDs are stored in entity NBT and synchronized to clients through entity data.
 */
public enum NpcPersonality {
    CALM(0.205D, false),
    FRIENDLY(0.235D, true),
    NERVOUS(0.255D, true),
    BOLD(0.265D, false),
    LAZY(0.175D, false),
    CURIOUS(0.245D, true);

    private final double movementSpeed;
    private final boolean avoidsMonsters;

    NpcPersonality(double movementSpeed, boolean avoidsMonsters) {
        this.movementSpeed = movementSpeed;
        this.avoidsMonsters = avoidsMonsters;
    }

    public double movementSpeed() {
        return movementSpeed;
    }

    public boolean avoidsMonsters() {
        return avoidsMonsters;
    }

    public static NpcPersonality byId(int id) {
        NpcPersonality[] values = values();
        return values[Math.floorMod(id, values.length)];
    }
}
