package com.cheemsquest.engine.skill;

import com.cheemsquest.engine.attribute.Element;
import com.cheemsquest.engine.model.Combatant;
import com.cheemsquest.engine.model.StatusEffect;
import com.cheemsquest.engine.model.StatusType;

import java.util.List;
import java.util.Optional;
import java.util.random.RandomGenerator;

public class Storm extends Spell {

    static final double MULTIPLIER = 0.6;
    static final int WET_TURNS = 2;

    public Storm() {
        super("STORM", "Storm", Targeting.ALL_ENEMIES, Element.WATER, MULTIPLIER, 35);
    }

    @Override
    public int cost(int rank) {
        return Ranks.of(rank, 35, 30);
    }

    @Override
    public List<String> rankBonuses() {
        return List.of("costs 30");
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
