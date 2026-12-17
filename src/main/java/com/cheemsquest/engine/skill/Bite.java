package com.cheemsquest.engine.skill;

import com.cheemsquest.engine.model.Combatant;

import java.util.List;
import java.util.random.RandomGenerator;

public class Bite implements Skill {

    static final double MULTIPLIER = 1.6;
    static final double MISS_CHANCE = 0.30;

    @Override
    public String code() {
        return "BITE";
    }

    @Override
    public String name() {
        return "Bite";
    }

    @Override
    public Targeting targeting() {
        return Targeting.SINGLE;
    }

    @Override
    public boolean finisher() {
        return true;
    }

    @Override
    public int cost() {
        return 20;
    }

    @Override
    public SkillResult use(Combatant user, List<Combatant> targets, RandomGenerator rng) {
        targeting().validate(targets);
        Combatant target = targets.getFirst();

        boolean lucky = user.consumeLuck();
        if (!lucky && rng.nextDouble() < MISS_CHANCE) {
            return new SkillResult(this, user, List.of(Hit.miss(target)));
        }
        Hit hit = DamageFormula.strike(user, target, MULTIPLIER, damageType(), lucky, rng);
        return new SkillResult(this, user, List.of(hit));
    }
}
