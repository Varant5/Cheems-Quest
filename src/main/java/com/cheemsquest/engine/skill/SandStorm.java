package com.cheemsquest.engine.skill;

import com.cheemsquest.engine.attribute.Element;
import com.cheemsquest.engine.model.Combatant;
import com.cheemsquest.engine.model.StatusEffect;
import com.cheemsquest.engine.model.StatusType;

import java.util.Optional;
import java.util.random.RandomGenerator;

public class SandStorm extends Spell {

    static final double MULTIPLIER = 0.5;
    static final int SLOW_TURNS = 2;
    static final int DODGE_CUT = 40;

    public SandStorm() {
        super("SAND_STORM", "Sand Storm", Targeting.ALL_ENEMIES, Element.EARTH, MULTIPLIER, 30);
    }

    @Override
    public Optional<StatusType> inflicts() {
        return Optional.of(StatusType.SLOW);
    }

    @Override
    Optional<StatusEffect> aftermath(Combatant user, RandomGenerator rng) {
        return Optional.of(StatusEffect.slow(SLOW_TURNS, DODGE_CUT));
    }
}
