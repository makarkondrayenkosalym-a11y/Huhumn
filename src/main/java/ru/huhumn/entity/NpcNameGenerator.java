package ru.huhumn.entity;

import java.util.Random;

/** Stable, seed-based civilian names. The same NPC keeps the same name after reloads. */
public final class NpcNameGenerator {
    private static final String[] FEMALE_FIRST = {
            "Anna", "Mia", "Sofia", "Emma", "Lena", "Nina", "Alice", "Clara",
            "Eva", "Maya", "Iris", "Julia", "Nora", "Zoe", "Olivia", "Mila"
    };
    private static final String[] MALE_FIRST = {
            "Alex", "Max", "Leo", "Daniel", "Lucas", "Ethan", "Noah", "Mark",
            "Oliver", "David", "Ryan", "Felix", "Oscar", "Theo", "Victor", "Adam"
    };
    private static final String[] LAST = {
            "Miller", "Carter", "Bennett", "Foster", "Reed", "Hayes", "Parker", "Brooks",
            "Turner", "Cooper", "Morgan", "Ward", "Baker", "Price", "Gray", "Russell",
            "Coleman", "Bailey", "Howard", "Murphy", "Bell", "Wood", "Ross", "Perry"
    };

    private NpcNameGenerator() {}

    public static String generate(int appearanceSeed, boolean female) {
        Random random = new Random(appearanceSeed ^ 0x4E50434D);
        String[] firstNames = female ? FEMALE_FIRST : MALE_FIRST;
        return firstNames[random.nextInt(firstNames.length)] + " "
                + LAST[random.nextInt(LAST.length)];
    }
}
