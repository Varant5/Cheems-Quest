package com.cheemsquest.engine.attribute;

public record StatBonus(Attributes attributes, CombatBonus combat) {

    public static final StatBonus NONE = new StatBonus(Attributes.ZERO, CombatBonus.NONE);

    public StatBonus {
        if (attributes == null || combat == null) {
            throw new IllegalArgumentException("attributes and combat are required");
        }
    }

    public static StatBonus of(CombatBonus combat) {
        return new StatBonus(Attributes.ZERO, combat);
    }

    public StatBonus plus(StatBonus other) {
        return new StatBonus(attributes.plus(other.attributes), combat.plus(other.combat));
    }
}
