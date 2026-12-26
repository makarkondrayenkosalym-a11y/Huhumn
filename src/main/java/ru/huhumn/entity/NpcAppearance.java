package ru.huhumn.entity;

import java.util.Random;

/** Deterministic resident appearance choices derived from a persistent identity seed. */
public record NpcAppearance(BodyType bodyType, int hairStyle, int faceVariant,
                            int outfitVariant, int skinVariant, int headwearVariant) {
    public static final int OUTFIT_VARIANTS = 48;

    public static NpcAppearance fromSeed(int seed) {
        Random random = new Random(seed);
        BodyType body = BodyType.values()[random.nextInt(BodyType.values().length)];
        int hair = random.nextInt(12);
        int face = random.nextInt(10);
        // Keep the legacy calls/order: body, face, hair and skin remain stable for old identities.
        int outfit = random.nextInt(16);
        int skin = random.nextInt(64);

        Random wardrobe = new Random((((long) seed) << 32)
                ^ (seed & 0xFFFFFFFFL) ^ 0x9E3779B97F4A7C15L);
        if (wardrobe.nextInt(100) < 44) outfit += 16;
        int headwear = wardrobe.nextInt(8);
        // Keep the original identity/body/face/hair/skin rolls unchanged.
        if (wardrobe.nextInt(100) < 28) outfit = 32 + wardrobe.nextInt(16);
        if (wardrobe.nextInt(100) < 30) headwear = 8 + wardrobe.nextInt(4);
        return new NpcAppearance(body, hair, face, outfit, skin, headwear);
    }

    public enum BodyType {
        SLIM(0.96F), AVERAGE(1.0F), FULL(1.045F), ATHLETIC(1.025F), MUSCULAR(1.06F);
        private final float widthScale;
        BodyType(float widthScale) { this.widthScale = widthScale; }
        public float widthScale() { return widthScale; }
    }
}
