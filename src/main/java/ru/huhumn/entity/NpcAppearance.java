package ru.huhumn.entity;

import java.util.Random;

/** Deterministic resident appearance choices derived from a persistent identity seed. */
public record NpcAppearance(BodyType bodyType, int hairStyle, int faceVariant,
                            int outfitVariant, int skinVariant, int headwearVariant,
                            int bodyAccessoryVariant) {
    public static final int OUTFIT_VARIANTS = 64;
    public static final int HEADWEAR_VARIANTS = 27;
    public static final int HAIR_STYLES = 18;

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
        // Preserve the old wardrobe stream and outfit roll order so existing residents
        // keep their same clothing variant. The first draw used to pick a common headwear
        // value and is now intentionally discarded.
        wardrobe.nextInt(8);
        if (wardrobe.nextInt(100) < 28) outfit = 32 + wardrobe.nextInt(16);

        // Headwear is intentionally rare: most residents keep their hair uncovered.
        // Each identity receives a stable roll, so the look never changes between sessions.
        int headwearRoll = wardrobe.nextInt(100);
        int headwear;
        if (headwearRoll < 4) headwear = 1;          // baseball cap
        else if (headwearRoll < 6) headwear = 2;     // snapback
        else if (headwearRoll < 8) headwear = 3;     // ribbed beanie
        else if (headwearRoll < 10) headwear = 4;    // bucket hat
        else if (headwearRoll < 11) headwear = 5;    // flat cap
        else if (headwearRoll < 12) headwear = 6;    // pom-pom beanie
        else if (headwearRoll < 13) headwear = 7;    // work hard hat
        else if (headwearRoll < 14) headwear = 8;    // sun hat
        else if (headwearRoll < 17) headwear = 9;    // everyday glasses
        else if (headwearRoll < 19) headwear = 10;   // sunglasses
        else if (headwearRoll < 20) headwear = 11;   // face covering
        else if (headwearRoll < 21) headwear = 12;   // scarf
        else if (headwearRoll < 22) headwear = 13;   // headphones
        else headwear = 0;

        // A separate post-headwear roll adds a rare bag without changing any legacy
        // body, face, hair, outfit, skin or headwear choices for existing identities.
        int accessoryRoll = wardrobe.nextInt(100);
        // Keep the 9% classic backpack group intact and add a separate 6% messenger-bag group.
        int bodyAccessory = accessoryRoll < 9 ? 1 : accessoryRoll < 15 ? 2 : 0;

        // Append this decision after every legacy appearance/accessory roll.
        // Old face, hair, skin, headwear and bag selections therefore keep their exact seed values.
        int extendedStyleRoll = wardrobe.nextInt(100);
        if (extendedStyleRoll < 20) {
            outfit = 48 + wardrobe.nextInt(8);
        }

        // Ten more urban headwear styles are a separate rare outcome among previously
        // bare-headed residents. Existing 1..13 headwear odds and all earlier seed rolls
        // remain unchanged; each new hat has the same deterministic selection weight.
        int extendedHeadwearRoll = wardrobe.nextInt(100);
        if (headwear == 0 && extendedHeadwearRoll < 7) {
            headwear = 14 + wardrobe.nextInt(10);
        }
        // Keep all old identity rolls untouched; six new styles use one late roll.
        int extendedHairRoll = wardrobe.nextInt(100);
        if (extendedHairRoll < 24) hair = 12 + wardrobe.nextInt(6);

        // Late rolls add new civilian headwear and outfits without altering previous
        // body, face, hair, clothing, accessory or existing headwear decisions.
        int lateHeadwearRoll = wardrobe.nextInt(100);
        if (headwear == 0 && lateHeadwearRoll < 6) headwear = 25 + wardrobe.nextInt(3);
        int lateWardrobeRoll = wardrobe.nextInt(100);
        if (lateWardrobeRoll < 18) outfit = 56 + wardrobe.nextInt(4);

        // These decisions are appended: every previous appearance roll remains unchanged.
        int lateTailoredRoll = wardrobe.nextInt(100);
        if (lateTailoredRoll < 12) outfit = 60 + wardrobe.nextInt(4);
        int lateAccessoryRoll = wardrobe.nextInt(100);
        if (bodyAccessory == 0) {
            if (lateAccessoryRoll < 4) bodyAccessory = 3;       // resident ID lanyard
            else if (lateAccessoryRoll < 8) bodyAccessory = 4;  // wristwatch
            else if (lateAccessoryRoll < 11) bodyAccessory = 5; // pendant necklace
            else if (lateAccessoryRoll < 14) bodyAccessory = 6; // layered street scarf
            else if (lateAccessoryRoll < 17) bodyAccessory = 7; // casual necktie
            else if (lateAccessoryRoll < 20) bodyAccessory = 8; // bracelet
        }
        // Sanitation staff are rare, seed-stable and wear the existing reflective work vest.
        if (Math.floorMod(seed >>> 7, 100) < 3) outfit = 23;
        // Six extra face structures are rolled after all legacy wardrobe choices, preserving
        // every existing clothing/accessory decision and all ten original expressions.
        int extendedFaceRoll = wardrobe.nextInt(100);
        if (extendedFaceRoll < 30) face = 10 + wardrobe.nextInt(6);
        return new NpcAppearance(body, hair, face, outfit, skin, headwear, bodyAccessory);
    }

    public enum BodyType {
        SLIM(0.91F), AVERAGE(1.0F), FULL(1.12F), ATHLETIC(1.045F), MUSCULAR(1.09F);
        private final float widthScale;
        BodyType(float widthScale) { this.widthScale = widthScale; }
        public float widthScale() { return widthScale; }
    }
}
