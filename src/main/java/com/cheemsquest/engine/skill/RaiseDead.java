package com.cheemsquest.engine.skill;

import com.cheemsquest.engine.model.Combatant;

import java.util.List;
import java.util.Optional;
import java.util.random.RandomGenerator;

public class RaiseDead implements Skill {

    static final String SKELETON = "SKELETON_DOGE";

    @Override
    public String code() {
        return "RAISE_DEAD";
    }

    @Override
    public String name() {
        return "Raise Dead";
    }

    @Override
    public Targeting targeting() {
        return Targeting.SELF;
    }

    @Override
    public Optional<String> summons() {
        return Optional.of(SKELETON);
    }

    @Override
    public SkillResult use(Combatant user, List<Combatant> targets, RandomGenerator rng) {
        targeting().validate(targets);
        return new SkillResult(this, user, List.of());
    }
}
