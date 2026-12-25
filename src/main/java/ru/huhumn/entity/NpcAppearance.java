package ru.huhumn.entity;

import java.util.Random;

/**
 * Deterministic appearance choices derived from the NPC's saved seed.
 * Keeping this data seed-based means the same NPC looks the same after reloads
 * without storing every cosmetic choice separately.
 */
public record NpcAppearance(
        BodyType bodyType,
        int hairStyle,
        int faceVariant,
        int outfitVariant,
        int skinVariant
) {
    public static NpcAppearance fromSeed(int seed) {
        Random random = new Random(seed);
        BodyType body = BodyType.values()[random.nextInt(BodyType.values().length)];
        int hair = random.nextInt(12);
        int face = random.nextInt(10);
        int outfit = random.nextInt(16);
        int skin = random.nextInt(64);
        return new NpcAppearance(body, hair, face, outfit, skin);
    }

    public enum BodyType {
        SLIM(0.96F),
        AVERAGE(1.0F),
        FULL(1.045F),
        ATHLETIC(1.025F),
        MUSCULAR(1.06F);

        private final float widthScale;

        BodyType(float widthScale) {
            this.widthScale = widthScale;
        }

        public float widthScale() {
            return widthScale;
        }
    }
}
