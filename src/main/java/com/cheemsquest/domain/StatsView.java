package com.cheemsquest.domain;

import com.cheemsquest.engine.attribute.Attribute;
import com.cheemsquest.engine.attribute.Attributes;
import com.cheemsquest.engine.attribute.CombatStats;
import com.cheemsquest.persistence.GameCharacter;

public record StatsView(
        int physicalAttack,
        int magicAttack,
        int physicalDefense,
        int magicDefense,
        int dodgePercent,
        int critPercent,
        Attributes attributes,
        Attribute mainAttribute,
        int attributePoints) {

    static StatsView of(GameCharacter character) {
        CombatStats stats = character.stats();
        return new StatsView(stats.physicalAttack(), stats.magicAttack(), stats.physicalDefense(),
                stats.magicDefense(), stats.dodgePercent(), stats.critPercent(), character.attributes(),
                character.mainAttribute(), character.attributePoints());
    }
}
