package com.cheemsquest.engine.skill;

import com.cheemsquest.engine.model.Combatant;

import java.util.List;
import java.util.random.RandomGenerator;

public class BoneBonk implements Skill {

    static final double MULTIPLIER = 1.1;

    @Override
    public String code() {
        return "BONE_BONK";
    }

    @Override
    public String name() {
        return "Bone Bonk";
    }

    @Override
    public Targeting targeting() {
        return Targeting.SINGLE;
    }

    @Override
    public SkillResult use(Combatant user, List<Combatant> targets, RandomGenerator rng) {
        targeting().validate(targets);
        Hit hit = DamageFormula.strike(this, user, targets.getFirst(), MULTIPLIER, user.consumeLuck(), rng);
        return new SkillResult(this, user, List.of(hit));
    }
}
