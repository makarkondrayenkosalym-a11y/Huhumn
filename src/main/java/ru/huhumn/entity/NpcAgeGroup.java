package ru.huhumn.entity;

/** Stable age/height profile derived from the NPC identity seed. */
public enum NpcAgeGroup {
    YOUNG_ADULT(0.03F), ADULT(0.04F), MIDDLE_AGED(0.22F), SENIOR(0.58F);
    private final float greyHairBlend;
    NpcAgeGroup(float greyHairBlend) { this.greyHairBlend = greyHairBlend; }
    public float greyHairBlend() { return greyHairBlend; }
    public static NpcAgeGroup fromSeed(int seed) {
        int roll = Math.floorMod(seed >>> 9, 100);
        if (roll < 18) return YOUNG_ADULT;
        if (roll < 62) return ADULT;
        if (roll < 86) return MIDDLE_AGED;
        return SENIOR;
    }
    public static float heightScaleFromSeed(int seed) {
        NpcAgeGroup age = fromSeed(seed);
        int heightRoll = Math.floorMod(Integer.rotateLeft(seed, 13), 1000);
        float variation = heightRoll / 999.0F;
        return switch (age) {
            case YOUNG_ADULT -> 0.86F + variation * 0.08F;
            case ADULT -> 0.94F + variation * 0.12F;
            case MIDDLE_AGED -> 0.91F + variation * 0.10F;
            case SENIOR -> 0.84F + variation * 0.10F;
        };
    }
    public static int[] tintHair(int[] original, int seed) {
        float blend = fromSeed(seed).greyHairBlend();
        if (blend <= 0.0F) return original;
        int[] grey = {174, 173, 166};
        return new int[] {
            Math.round(original[0] * (1.0F - blend) + grey[0] * blend),
            Math.round(original[1] * (1.0F - blend) + grey[1] * blend),
            Math.round(original[2] * (1.0F - blend) + grey[2] * blend)
        };
    }
}
