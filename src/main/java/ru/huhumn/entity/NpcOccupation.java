package ru.huhumn.entity;

/**
 * A resident's visible occupation is inferred from their existing deterministic clothing style.
 * This adds no saved field or network payload: old NPCs and multiplayer clients derive the
 * same occupation from the outfit variant they already know.
 */
public enum NpcOccupation {
    RESIDENT("resident"),
    CONSTRUCTION_WORKER("construction_worker"),
    OFFICE_WORKER("office_worker"),
    MECHANIC("mechanic"),
    ATHLETE("athlete"),
    CAFE_WORKER("cafe_worker"),
    COURIER("courier"),
    POSTAL_WORKER("postal_worker"),
    SECURITY_GUARD("security_guard"),
    MEDICAL_WORKER("medical_worker"),
    PARK_RANGER("park_ranger");

    private final String id;

    NpcOccupation(String id) { this.id = id; }

    public String translationKey() { return "career.huhumn.occupation." + id; }

    public static NpcOccupation fromOutfitVariant(int outfitVariant) {
        return switch (outfitVariant) {
            case 3, 23 -> CONSTRUCTION_WORKER;
            case 9, 34 -> OFFICE_WORKER;
            case 10, 22, 45 -> MECHANIC;
            case 13, 39 -> ATHLETE;
            case 14, 37 -> CAFE_WORKER;
            case 30 -> COURIER;
            case 38 -> POSTAL_WORKER;
            case 42 -> SECURITY_GUARD;
            case 43 -> MEDICAL_WORKER;
            case 44 -> PARK_RANGER;
            case 48, 50, 55, 57 -> OFFICE_WORKER;
            case 52, 58 -> COURIER;
            case 59 -> CAFE_WORKER;
            case 53 -> CONSTRUCTION_WORKER;
            case 60 -> MECHANIC;
            case 61, 63 -> OFFICE_WORKER;
            default -> RESIDENT;
        };
    }
}
