package com.cheemsquest.engine.skill;

import com.cheemsquest.engine.model.Combatant;
import com.cheemsquest.engine.model.StatusEffect;
import com.cheemsquest.engine.model.StatusType;

import java.util.List;
import java.util.random.RandomGenerator;

public class Rage implements Skill {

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
    public List<String> rankBonuses() {
        return List.of("+45% damage", "lasts 4 turns");
    }

    @Override
    public SkillResult use(Combatant user, List<Combatant> targets, RandomGenerator rng) {
        targeting().validate(targets);
        int rank = user.rankOf(code());
        StatusEffect rage = StatusEffect.rage(Ranks.of(rank, 3, 3, 4), Ranks.of(rank, 35, 45, 45));
        user.afflict(rage);
        return new SkillResult(this, user, List.of(Hit.effect(user, rage)));
    }
}
