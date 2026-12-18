package com.cheemsquest.engine.skill;

import com.cheemsquest.engine.attribute.Element;
import com.cheemsquest.engine.model.Combatant;
import com.cheemsquest.engine.model.StatusEffect;
import com.cheemsquest.engine.model.StatusType;

import java.util.List;
import java.util.Optional;
import java.util.random.RandomGenerator;

public class ThunderStrike extends Spell {

    static final double MULTIPLIER = 1.15;
    static final int SHOCK_TURNS = 2;
    static final int SKIP_CHANCE = 25;

    public ThunderStrike() {
        super("THUNDER_STRIKE", "Thunder Strike", Targeting.SINGLE, Element.LIGHTNING, MULTIPLIER, 30);
    }

    @Override
    public List<String> rankBonuses() {
        return List.of("50% shock chance");
    }

    @Override
    public Optional<StatusType> inflicts() {
        return Optional.of(StatusType.SHOCKED);
    }

    @Override
    Optional<StatusEffect> aftermath(Combatant user, RandomGenerator rng) {
        return rng.nextDouble() < Ranks.of(user.rankOf(code()), 0.30, 0.50)
                ? Optional.of(StatusEffect.shocked(SHOCK_TURNS, SKIP_CHANCE))
                : Optional.empty();
    }
}
