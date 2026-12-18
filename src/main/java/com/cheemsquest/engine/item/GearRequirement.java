package com.cheemsquest.engine.item;

public enum GearRequirement {
    TWO_HANDED_WEAPON("a two-handed weapon"),
    SHIELD("a shield"),
    OFF_HAND_BLADE("an off-hand blade");

    private final String description;

    GearRequirement(String description) {
        this.description = description;
    }

    public String description() {
        return description;
    }

    boolean metBy(Loadout loadout) {
        return switch (this) {
            case TWO_HANDED_WEAPON -> loadout.twoHanded();
            case SHIELD -> loadout.offHand().filter(kind -> kind == OffHandKind.SHIELD).isPresent();
            case OFF_HAND_BLADE -> loadout.offHand().filter(OffHandKind::isBlade).isPresent();
        };
    }
}
