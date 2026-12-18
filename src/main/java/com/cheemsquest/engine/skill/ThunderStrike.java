package com.cheemsquest.engine.skill;

import com.cheemsquest.engine.attribute.Element;
import com.cheemsquest.engine.model.Combatant;
import com.cheemsquest.engine.model.StatusEffect;
import com.cheemsquest.engine.model.StatusType;

import java.util.Optional;
import java.util.random.RandomGenerator;

public class ThunderStrike extends Spell {

    static final double MULTIPLIER = 1.2;
    static final double SHOCK_CHANCE = 0.30;
    static final int SHOCK_TURNS = 2;
    static final int SKIP_CHANCE = 25;

    public ThunderStrike() {
        super("THUNDER_STRIKE", "Thunder Strike", Targeting.SINGLE, Element.LIGHTNING, MULTIPLIER, 30);
    }

    @Override
    public Optional<StatusType> inflicts() {
        return Optional.of(StatusType.SHOCKED);
    }

    @Override
    Optional<StatusEffect> aftermath(Combatant user, RandomGenerator rng) {
        return rng.nextDouble() < SHOCK_CHANCE
                ? Optional.of(StatusEffect.shocked(SHOCK_TURNS, SKIP_CHANCE))
                : Optional.empty();
    }
}
