package com.cheemsquest.engine.model;

import com.cheemsquest.engine.attribute.CombatStats;

public record Stats(int maxHp, int attack, int defense) {

    public Stats {
        if (maxHp <= 0) {
            throw new IllegalArgumentException("maxHp must be positive, got " + maxHp);
        }
        if (attack < 0 || defense < 0) {
            throw new IllegalArgumentException("attack and defense cannot be negative");
        }
    }

    public Stats plus(StatBonus bonus) {
        return new Stats(maxHp + bonus.maxHp(), attack + bonus.attack(), defense + bonus.defense());
    }

    public CombatStats toCombatStats() {
        return CombatStats.basic(maxHp, attack, defense);
    }
}
