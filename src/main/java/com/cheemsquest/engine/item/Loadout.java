package com.cheemsquest.engine.item;

import java.util.Optional;

public record Loadout(boolean twoHanded, Optional<OffHandKind> offHand) {

    public static final Loadout EMPTY = new Loadout(false, Optional.empty());

    public Loadout {
        if (offHand == null) {
            throw new IllegalArgumentException("offHand is required, use Optional.empty()");
        }
        if (twoHanded && offHand.isPresent()) {
            throw new IllegalArgumentException("a two-handed weapon leaves no paw for an off-hand");
        }
    }

    public boolean satisfies(GearRequirement requirement) {
        return requirement.metBy(this);
    }
}
