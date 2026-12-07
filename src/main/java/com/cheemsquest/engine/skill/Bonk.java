package com.cheemsquest.engine.skill;

import com.cheemsquest.engine.model.Combatant;

import java.util.List;
import java.util.random.RandomGenerator;

public class Bonk implements Skill {

    static final double MULTIPLIER = 1.0;

    @Override
    public String code() {
        return "BONK";
    }

    @Override
    public String name() {
        return "Bonk";
    }

    @Override
    public Targeting targeting() {
        return Targeting.SINGLE;
    }

    @Override
    public SkillResult use(Combatant user, List<Combatant> targets, RandomGenerator rng) {
        targeting().validate(targets);
        Hit hit = DamageFormula.strike(user, targets.getFirst(), MULTIPLIER, damageType(), user.consumeLuck(), rng);
        return new SkillResult(this, user, List.of(hit));
    }
}
