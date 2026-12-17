package com.cheemsquest.engine.skill;

import com.cheemsquest.engine.model.Combatant;

import java.util.ArrayList;
import java.util.List;
import java.util.random.RandomGenerator;

public class DoubleNibble implements Skill {

    static final double MULTIPLIER = 0.65;
    static final int BITES = 2;

    @Override
    public String code() {
        return "DOUBLE_NIBBLE";
    }

    @Override
    public String name() {
        return "Double Nibble";
    }

    @Override
    public Targeting targeting() {
        return Targeting.SINGLE;
    }

    @Override
    public int cost() {
        return 10;
    }

    @Override
    public SkillResult use(Combatant user, List<Combatant> targets, RandomGenerator rng) {
        targeting().validate(targets);
        Combatant target = targets.getFirst();

        boolean lucky = user.consumeLuck();
        List<Hit> hits = new ArrayList<>();
        for (int bite = 0; bite < BITES && target.isAlive(); bite++) {
            hits.add(DamageFormula.strike(user, target, MULTIPLIER, damageType(), lucky, rng));
        }
        return new SkillResult(this, user, hits);
    }
}
