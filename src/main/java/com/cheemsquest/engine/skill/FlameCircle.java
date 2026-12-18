package com.cheemsquest.engine.skill;

import com.cheemsquest.engine.attribute.Element;
import com.cheemsquest.engine.model.Combatant;
import com.cheemsquest.engine.model.StatusEffect;
import com.cheemsquest.engine.model.StatusType;

import java.util.Optional;
import java.util.random.RandomGenerator;

public class FlameCircle extends Spell {

    static final double MULTIPLIER = 0.45;
    static final int BURN_TURNS = 1;

    public FlameCircle() {
        super("FLAME_CIRCLE", "Flame Circle", Targeting.ALL_ENEMIES, Element.FIRE, MULTIPLIER, 40);
    }

    @Override
    public Optional<StatusType> inflicts() {
        return Optional.of(StatusType.BURN);
    }

    @Override
    Optional<StatusEffect> aftermath(Combatant user, RandomGenerator rng) {
        return Optional.of(StatusEffect.burn(BURN_TURNS, Math.max(2, user.getStats().magicAttack() / 8)));
    }
}
