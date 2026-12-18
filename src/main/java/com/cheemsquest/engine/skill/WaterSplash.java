package com.cheemsquest.engine.skill;

import com.cheemsquest.engine.attribute.Element;
import com.cheemsquest.engine.model.Combatant;
import com.cheemsquest.engine.model.StatusEffect;
import com.cheemsquest.engine.model.StatusType;

import java.util.Optional;
import java.util.random.RandomGenerator;

public class WaterSplash extends Spell {

    static final double MULTIPLIER = 1.0;
    static final int WET_TURNS = 2;

    public WaterSplash() {
        super("WATER_SPLASH", "Water Splash", Targeting.SINGLE, Element.WATER, MULTIPLIER, 15);
    }

    @Override
    public Optional<StatusType> inflicts() {
        return Optional.of(StatusType.WET);
    }

    @Override
    Optional<StatusEffect> aftermath(Combatant user, RandomGenerator rng) {
        return Optional.of(StatusEffect.wet(WET_TURNS));
    }
}
