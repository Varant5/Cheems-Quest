package com.cheemsquest.engine.skill;

import com.cheemsquest.engine.model.Combatant;

import java.util.List;
import java.util.Optional;
import java.util.random.RandomGenerator;

public class Fame implements Skill {

    static final String FAN = "NEW_YEAR_NEW_ME_DOGE";

    @Override
    public String code() {
        return "FAME";
    }

    @Override
    public String name() {
        return "Fame";
    }

    @Override
    public Targeting targeting() {
        return Targeting.SELF;
    }

    @Override
    public Optional<String> summons() {
        return Optional.of(FAN);
    }

    @Override
    public SkillResult use(Combatant user, List<Combatant> targets, RandomGenerator rng) {
        targeting().validate(targets);
        return new SkillResult(this, user, List.of());
    }
}
