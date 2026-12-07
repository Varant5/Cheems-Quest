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
        return CombatStats.physical(maxHp, attack, defense);
    }

    public Stats scaled(int percent) {
        return new Stats(scale(maxHp, percent), scale(attack, percent), defense);
    }

    public static int scale(int value, int percent) {
        if (percent <= 0) {
            throw new IllegalArgumentException("percent must be positive, got " + percent);
        }
        return (int) Math.round(value * percent / 100.0);
    }
}
