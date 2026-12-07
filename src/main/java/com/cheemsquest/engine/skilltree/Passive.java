package com.cheemsquest.engine.skilltree;

import com.cheemsquest.engine.attribute.Attribute;
import com.cheemsquest.engine.attribute.Attributes;
import com.cheemsquest.engine.attribute.CombatBonus;
import com.cheemsquest.engine.attribute.StatBonus;

public record Passive(PassiveEffect effect, int amount) {

    public Passive {
        if (effect == null) {
            throw new IllegalArgumentException("effect is required");
        }
        if (amount <= 0) {
            throw new IllegalArgumentException("passive amount must be positive, got " + amount);
        }
    }

    public static int percentOf(int amount, int percent) {
        if (amount < 0 || percent < 0) {
            throw new IllegalArgumentException("amount and percent cannot be negative, got " + amount + ", " + percent);
        }
        return (amount * percent + 99) / 100;
    }

    public StatBonus statBonus() {
        return switch (effect) {
            case STRENGTH -> new StatBonus(Attributes.ZERO.plus(Attribute.STRENGTH, amount), CombatBonus.NONE);
            case VITALITY -> new StatBonus(Attributes.ZERO.plus(Attribute.VITALITY, amount), CombatBonus.NONE);
            case DEFENSE -> StatBonus.of(new CombatBonus(0, 0, 0, amount, 0, 0, 0));
            case CRIT_PERCENT -> StatBonus.of(new CombatBonus(0, 0, 0, 0, 0, 0, amount));
            case GOLD_PERCENT, EXPERIENCE_PERCENT -> StatBonus.NONE;
        };
    }
}
