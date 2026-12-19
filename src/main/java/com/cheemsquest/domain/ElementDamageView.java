package com.cheemsquest.domain;

import com.cheemsquest.engine.attribute.Element;
import com.cheemsquest.engine.skilltree.PassiveEffect;
import com.cheemsquest.persistence.GameCharacter;

public record ElementDamageView(int fire, int water, int earth, int lightning) {

    static ElementDamageView of(GameCharacter character) {
        return new ElementDamageView(percent(character, Element.FIRE), percent(character, Element.WATER),
                percent(character, Element.EARTH), percent(character, Element.LIGHTNING));
    }

    private static int percent(GameCharacter character, Element element) {
        return character.percentBonus(PassiveEffect.damageOf(element));
    }
}
