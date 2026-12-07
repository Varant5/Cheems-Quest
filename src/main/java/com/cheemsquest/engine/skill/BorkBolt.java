package com.cheemsquest.engine.skill;

import com.cheemsquest.engine.attribute.DamageType;
import com.cheemsquest.engine.model.Combatant;

import java.util.List;
import java.util.random.RandomGenerator;

public class BorkBolt implements Skill {

    static final double MULTIPLIER = 1.0;

    @Override
    public String code() {
        return "BORK_BOLT";
    }

    @Override
    public String name() {
        return "Bork Bolt";
    }

    @Override
    public Targeting targeting() {
        return Targeting.SINGLE;
    }

    @Override
    public DamageType damageType() {
        return DamageType.MAGIC;
    }

    @Override
    public SkillResult use(Combatant user, List<Combatant> targets, RandomGenerator rng) {
        targeting().validate(targets);
        Hit hit = DamageFormula.strike(user, targets.getFirst(), MULTIPLIER, damageType(), user.consumeLuck(), rng);
        return new SkillResult(this, user, List.of(hit));
    }
}
