package com.cheemsquest.engine.skill;

import com.cheemsquest.engine.attribute.Element;

public class EarthSpike extends Spell {

    static final double MULTIPLIER = 1.4;

    public EarthSpike() {
        super("EARTH_SPIKE", "Earth Spike", Targeting.SINGLE, Element.EARTH, MULTIPLIER, 25);
    }

    @Override
    public int penetrationPercent() {
        return 25;
    }
}
