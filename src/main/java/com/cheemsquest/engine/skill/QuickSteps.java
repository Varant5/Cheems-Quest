package com.cheemsquest.engine.skill;

import com.cheemsquest.engine.model.Combatant;

import java.util.List;
import java.util.random.RandomGenerator;

public class QuickSteps implements Skill {

    static final int COOLDOWN = 3;

    @Override
    public String code() {
        return "QUICK_STEPS";
    }

    @Override
    public String name() {
        return "Quick Steps";
    }

    @Override
    public Targeting targeting() {
        return Targeting.SELF;
    }

    @Override
    public int cooldown() {
        return COOLDOWN;
    }

    @Override
    public boolean extraAction() {
        return true;
    }

    @Override
    public SkillResult use(Combatant user, List<Combatant> targets, RandomGenerator rng) {
        targeting().validate(targets);
        return new SkillResult(this, user, List.of());
    }
}
