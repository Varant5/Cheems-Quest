package com.cheemsquest.engine.item;

import com.cheemsquest.engine.attribute.Element;
import com.cheemsquest.engine.skill.Skill;

import java.util.EnumSet;
import java.util.Optional;
import java.util.Set;

public record Loadout(boolean twoHanded, Optional<OffHandKind> offHand, Set<Element> elements) {

    public static final Loadout EMPTY = new Loadout(false, Optional.empty());

    public Loadout {
        if (offHand == null) {
            throw new IllegalArgumentException("offHand is required, use Optional.empty()");
        }
        if (elements == null) {
            throw new IllegalArgumentException("elements are required, use Set.of()");
        }
        if (twoHanded && offHand.isPresent()) {
            throw new IllegalArgumentException("a two-handed weapon leaves no paw for an off-hand");
        }
        elements = elements.isEmpty() ? Set.of() : Set.copyOf(EnumSet.copyOf(elements));
    }

    public Loadout(boolean twoHanded, Optional<OffHandKind> offHand) {
        this(twoHanded, offHand, Set.of());
    }

    public boolean satisfies(GearRequirement requirement) {
        return requirement.metBy(this);
    }

    public boolean channels(Element element) {
        return elements.contains(element);
    }

    public boolean allows(Skill skill) {
        return skill.requires().map(this::satisfies).orElse(true)
                && skill.element().map(this::channels).orElse(true);
    }
}
