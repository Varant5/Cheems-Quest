package com.cheemsquest.engine.attribute;

public record CombatStats(
        int maxHp,
        int physicalAttack,
        int magicAttack,
        int physicalDefense,
        int magicDefense,
        int dodgePercent,
        int critPercent) {

    public CombatStats {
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

    public static CombatStats physical(int maxHp, int attack, int defense) {
        return new CombatStats(maxHp, attack, 0, defense, 0, 0, 0);
    }

    public CombatStats plus(CombatBonus bonus) {
        return new CombatStats(
                maxHp + bonus.maxHp(),
                physicalAttack + bonus.physicalAttack(),
                magicAttack + bonus.magicAttack(),
                physicalDefense + bonus.physicalDefense(),
                magicDefense + bonus.magicDefense(),
                dodgePercent + bonus.dodgePercent(),
                critPercent + bonus.critPercent());
    }
}
