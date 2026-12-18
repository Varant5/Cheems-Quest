package com.cheemsquest.engine.skill;

import com.cheemsquest.engine.model.Combatant;
import com.cheemsquest.engine.model.StatusEffect;
import com.cheemsquest.engine.model.StatusType;

import java.util.List;
import java.util.random.RandomGenerator;

public class InTheShadow implements Skill {

    static final int TURNS = 2;
    static final int DODGE_PERCENT = 30;

    @Override
    public String code() {
        return "IN_THE_SHADOW";
    }

    @Override
    public String name() {
        return "In the Shadow";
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
        return !user.has(StatusType.HIDDEN);
    }

    @Override
    public SkillResult use(Combatant user, List<Combatant> targets, RandomGenerator rng) {
        targeting().validate(targets);
        StatusEffect hidden = StatusEffect.hidden(TURNS, DODGE_PERCENT);
        user.afflict(hidden);
        return new SkillResult(this, user, List.of(Hit.effect(user, hidden)));
    }
}
