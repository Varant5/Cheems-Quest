package com.cheemsquest.engine.attribute;

import java.util.Objects;

public record CombatStats(
        int maxHp,
        int physicalAttack,
        int magicAttack,
        int physicalDefense,
        int magicDefense,
        int dodgePercent,
        int critPercent,
        Resistances resistances) {

    public CombatStats {
        Objects.requireNonNull(resistances, "resistances");
        if (maxHp <= 0) {
            throw new IllegalArgumentException("maxHp must be positive, got " + maxHp);
        }
        if (physicalAttack < 0 || magicAttack < 0 || physicalDefense < 0 || magicDefense < 0) {
            throw new IllegalArgumentException("attacks and defenses cannot be negative");
        }
        if (dodgePercent < 0 || dodgePercent > 100 || critPercent < 0 || critPercent > 100) {
            throw new IllegalArgumentException("dodge and crit must be in [0, 100]");
        }
    }

    public CombatStats(int maxHp, int physicalAttack, int magicAttack, int physicalDefense, int magicDefense,
                       int dodgePercent, int critPercent) {
        this(maxHp, physicalAttack, magicAttack, physicalDefense, magicDefense, dodgePercent, critPercent,
                Resistances.NONE);
    }

    public CombatStats withResistances(Resistances resistances) {
        return new CombatStats(maxHp, physicalAttack, magicAttack, physicalDefense, magicDefense, dodgePercent,
                critPercent, resistances);
    }

    public static CombatStats basic(int maxHp, int attack, int defense) {
        return new CombatStats(maxHp, attack, attack, defense, defense, 0, 0);
    }

    public int attack(DamageType type) {
        return switch (type) {
            case PHYSICAL -> physicalAttack;
            case MAGIC -> magicAttack;
        };
    }

    public int defense(DamageType type) {
        return switch (type) {
            case PHYSICAL -> physicalDefense;
            case MAGIC -> magicDefense;
        };
    }

    public CombatStats scaled(int percent) {
        int attackPercent = (100 + percent) / 2;
        return new CombatStats(scale(maxHp, percent), scale(physicalAttack, attackPercent),
                scale(magicAttack, attackPercent), physicalDefense, magicDefense, dodgePercent, critPercent,
                resistances);
    }

    public static int scale(int value, int percent) {
        if (percent <= 0) {
            throw new IllegalArgumentException("percent must be positive, got " + percent);
        }
        return (int) Math.round(value * percent / 100.0);
    }

    public CombatStats plus(CombatBonus bonus) {
        return new CombatStats(
                maxHp + bonus.maxHp(),
                physicalAttack + bonus.physicalAttack(),
                magicAttack + bonus.magicAttack(),
                physicalDefense + bonus.physicalDefense(),
                magicDefense + bonus.magicDefense(),
                dodgePercent + bonus.dodgePercent(),
                critPercent + bonus.critPercent(),
                resistances);
    }
}
