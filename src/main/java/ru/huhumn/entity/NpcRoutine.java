package ru.huhumn.entity;

/**
 * Six deterministic daily activity patterns. The pattern is calculated from identity
 * fields already stored on the NPC and sent to clients for its dossier, so old saves
 * need no migration and the network protocol does not change.
 */
public enum NpcRoutine {
    EARLY_BIRD("early_bird", 0L, 7_500L),
    DAY_WORKER("day_worker", 1_000L, 11_000L),
    LATE_STARTER("late_starter", 3_500L, 14_000L),
    NIGHT_OWL("night_owl", 9_500L, 2_000L),
    WANDERER("wanderer", 500L, 15_000L),
    HOMEBOUND("homebound", 2_000L, 9_000L);

    private final String id;
    private final long startTick;
    private final long endTick;

    NpcRoutine(String id, long startTick, long endTick) {
        this.id = id;
        this.startTick = startTick;
        this.endTick = endTick;
    }

    public boolean isActive(long dayTime) {
        long time = Math.floorMod(dayTime, 24_000L);
        if (startTick < endTick) {
            return time >= startTick && time < endTick;
        }
        // Overnight activities continue from the evening into the following morning.
        return time >= startTick || time < endTick;
    }

    public String translationKey() {
        return "career.huhumn.routine." + id;
    }

    public String hoursTranslationKey() {
        return "career.huhumn.routine.hours." + id;
    }

    public static NpcRoutine fromAppearance(int bodyType, int hairStyle, int outfitVariant,
                                             int personality, boolean female) {
        int identity = bodyType * 31 + hairStyle * 17 + outfitVariant * 13
                + personality * 7 + (female ? 5 : 0);
        return values()[Math.floorMod(identity, values().length)];
    }

    public static NpcRoutine byId(int id) {
        return values()[Math.floorMod(id, values().length)];
    }
}
