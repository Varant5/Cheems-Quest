package com.cheemsquest.domain;

import com.cheemsquest.persistence.GameCharacter;

public record AttributesView(int hp, int maxHp, StatsView stats) {

    static AttributesView from(GameCharacter character) {
        return new AttributesView(character.getCurrentHp(), character.stats().maxHp(), StatsView.of(character));
    }
}
