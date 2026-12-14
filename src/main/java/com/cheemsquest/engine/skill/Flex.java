package com.cheemsquest.engine.skill;

import com.cheemsquest.engine.model.Combatant;
import com.cheemsquest.engine.model.StatusEffect;
import com.cheemsquest.engine.model.StatusType;

import java.util.List;
import java.util.random.RandomGenerator;

public class Flex implements Skill {

    static final int BONUS_PERCENT = 60;

    @Override
    public String code() {
        return "FLEX";
    }

    @Override
    public String name() {
        return "Flex";
    }

    @Override
    public Targeting targeting() {
        return Targeting.SELF;
    }

    @Override
    public boolean usefulFor(Combatant user) {
        return !user.has(StatusType.PUMPED);
    }

    @Override
    public SkillResult use(Combatant user, List<Combatant> targets, RandomGenerator rng) {
        targeting().validate(targets);
        StatusEffect pumped = StatusEffect.pumped(BONUS_PERCENT);
        user.afflict(pumped);
        return new SkillResult(this, user, List.of(Hit.effect(user, pumped)));
    }
}
