package com.cheemsquest.engine.skill;

import com.cheemsquest.engine.model.Combatant;
import com.cheemsquest.engine.model.StatusEffect;
import com.cheemsquest.engine.model.StatusType;

import java.util.List;
import java.util.random.RandomGenerator;

public class Rage implements Skill {

    static final int BONUS_PERCENT = 35;
    static final int TURNS = 3;

    @Override
    public String code() {
        return "RAGE";
    }

    @Override
    public String name() {
        return "Rage";
    }

    @Override
    public Targeting targeting() {
        return Targeting.SELF;
    }

    @Override
    public int cost() {
        return 20;
    }

    @Override
    public boolean usefulFor(Combatant user) {
        return !user.has(StatusType.RAGE);
    }

    @Override
    public SkillResult use(Combatant user, List<Combatant> targets, RandomGenerator rng) {
        targeting().validate(targets);
        StatusEffect rage = StatusEffect.rage(TURNS, BONUS_PERCENT);
        user.afflict(rage);
        return new SkillResult(this, user, List.of(Hit.effect(user, rage)));
    }
}
