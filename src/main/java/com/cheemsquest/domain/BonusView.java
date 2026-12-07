package com.cheemsquest.domain;

import com.cheemsquest.engine.attribute.Attributes;
import com.cheemsquest.engine.attribute.CombatBonus;
import com.cheemsquest.engine.attribute.GearBonus;

public record BonusView(
        int maxHp,
        int physicalAttack,
        int magicAttack,
        int physicalDefense,
        int magicDefense,
        int strength,
        int agility,
        int intelligence,
        int vitality,
        int luck) {

    static BonusView of(GearBonus bonus) {
        CombatBonus combat = bonus.combat();
        Attributes attributes = bonus.attributes();
        return new BonusView(combat.maxHp(), combat.physicalAttack(), combat.magicAttack(),
                combat.physicalDefense(), combat.magicDefense(), attributes.strength(), attributes.agility(),
                attributes.intelligence(), attributes.vitality(), attributes.luck());
    }
}
