package com.cheemsquest.engine.skill;

import com.cheemsquest.engine.attribute.Element;

import java.util.List;

public class EarthSpike extends Spell {

    static final double MULTIPLIER = 1.4;

    public EarthSpike() {
        super("EARTH_SPIKE", "Earth Spike", Targeting.SINGLE, Element.EARTH, MULTIPLIER, 25);
    }

    @Override
    public int penetrationPercent() {
        return 25;
    }

    @Override
    public int penetrationPercent(int rank) {
        return Ranks.of(rank, 25, 40);
    }

    @Override
    public List<String> rankBonuses() {
        return List.of("ignores 40% defense and resistance");
    }
}
