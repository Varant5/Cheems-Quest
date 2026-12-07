package com.cheemsquest.engine.attribute;

public record GearBonus(Attributes attributes, CombatBonus combat) {

    public static final GearBonus NONE = new GearBonus(Attributes.ZERO, CombatBonus.NONE);

    public GearBonus {
        if (attributes == null || combat == null) {
            throw new IllegalArgumentException("attributes and combat are required");
        }
    }

    public static GearBonus of(CombatBonus combat) {
        return new GearBonus(Attributes.ZERO, combat);
    }

    public GearBonus plus(GearBonus other) {
        return new GearBonus(attributes.plus(other.attributes), combat.plus(other.combat));
    }
}
