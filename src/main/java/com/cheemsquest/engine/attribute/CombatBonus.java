package com.cheemsquest.engine.attribute;

public record CombatBonus(
        int maxHp,
        int physicalAttack,
        int magicAttack,
        int physicalDefense,
        int magicDefense,
        int dodgePercent,
        int critPercent) {

    public static final CombatBonus NONE = new CombatBonus(0, 0, 0, 0, 0, 0, 0);

    public CombatBonus plus(CombatBonus other) {
        return new CombatBonus(
                maxHp + other.maxHp,
                physicalAttack + other.physicalAttack,
                magicAttack + other.magicAttack,
                physicalDefense + other.physicalDefense,
                magicDefense + other.magicDefense,
                dodgePercent + other.dodgePercent,
                critPercent + other.critPercent);
    }
}
