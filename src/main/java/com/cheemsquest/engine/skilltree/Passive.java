package com.cheemsquest.engine.skilltree;

import com.cheemsquest.engine.attribute.CombatBonus;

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

    public CombatBonus combatBonus() {
        return switch (effect) {
            case ATTACK -> new CombatBonus(0, amount, 0, 0, 0, 0, 0);
            case DEFENSE -> new CombatBonus(0, 0, 0, amount, 0, 0, 0);
            case MAX_HP -> new CombatBonus(amount, 0, 0, 0, 0, 0, 0);
            case CRIT_PERCENT -> new CombatBonus(0, 0, 0, 0, 0, 0, amount);
            case GOLD_PERCENT, EXPERIENCE_PERCENT -> CombatBonus.NONE;
        };
    }
}
