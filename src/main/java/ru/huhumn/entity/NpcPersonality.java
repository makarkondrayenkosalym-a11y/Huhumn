package ru.huhumn.entity;

/**
 * Lightweight, persistent personality archetypes used to vary everyday NPC behaviour.
 * IDs are stored in entity NBT and synchronized to clients through entity data.
 */
public enum NpcPersonality {
    CALM(0.205D, false, "Calm"),
    FRIENDLY(0.235D, true, "Friendly"),
    NERVOUS(0.255D, true, "Nervous"),
    BOLD(0.265D, false, "Bold"),
    LAZY(0.175D, false, "Lazy"),
    CURIOUS(0.245D, true, "Curious");

    private final double movementSpeed;
    private final boolean avoidsMonsters;
    private final String displayName;

    NpcPersonality(double movementSpeed, boolean avoidsMonsters, String displayName) {
        this.movementSpeed = movementSpeed;
        this.avoidsMonsters = avoidsMonsters;
        this.displayName = displayName;
    }

    public double movementSpeed() {
        return movementSpeed;
    }

    public boolean avoidsMonsters() {
        return avoidsMonsters;
    }

    public String displayName() {
        return displayName;
    }

    public static NpcPersonality byId(int id) {
        NpcPersonality[] values = values();
        return values[Math.floorMod(id, values.length)];
    }
}
