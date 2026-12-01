package com.cheemsquest.engine.skilltree;

import com.cheemsquest.engine.model.StatBonus;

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
            case ATTACK -> new StatBonus(0, amount, 0);
            case DEFENSE -> new StatBonus(0, 0, amount);
            case MAX_HP -> new StatBonus(amount, 0, 0);
            case GOLD_PERCENT, CRIT_PERCENT, EXPERIENCE_PERCENT -> StatBonus.NONE;
        };
    }
}
