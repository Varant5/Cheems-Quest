package com.cheemsquest.domain;

import com.cheemsquest.engine.attribute.Attributes;
import com.cheemsquest.persistence.GameCharacter;

public record AttributesView(
        int hp,
        int maxHp,
        StatsView stats,
        Attributes baseAttributes,
        int resetCost,
        boolean resetHere) {

    static int resetCost(GameCharacter character) {
        return character.allocatedAttributes().total() * GameRules.ATTRIBUTE_RESET_COST_PER_POINT;
    }

    static AttributesView from(GameCharacter character) {
        boolean atHome = GameRules.HOME_LOCATION.equals(character.getLocation().getCode());
        return new AttributesView(character.getCurrentHp(), character.stats().maxHp(), StatsView.of(character),
                character.baseAttributes(), resetCost(character), atHome);
    }
}
