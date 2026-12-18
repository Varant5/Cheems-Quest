package com.cheemsquest.engine.skill;

import com.cheemsquest.engine.model.Combatant;
import com.cheemsquest.engine.model.StatusEffect;
import com.cheemsquest.engine.model.StatusType;

import java.util.List;
import java.util.random.RandomGenerator;

public class LightningSpeed implements Skill {

    static final int DOUBLE_TURNS = 2;

    @Override
    public String code() {
        return "LIGHTNING_SPEED";
    }

    @Override
    public String name() {
        return "Lightning Speed";
    }

    @Override
    public Targeting targeting() {
        return Targeting.SELF;
    }

    @Override
    public int cost() {
        return 35;
    }

    @Override
    public int cost(int rank) {
        return Ranks.of(rank, 35, 25);
    }

    @Override
    public List<String> rankBonuses() {
        return List.of("costs 25");
    }

    @Override
    public boolean usefulFor(Combatant user) {
        return !user.has(StatusType.HASTE);
    }

    @Override
    public SkillResult use(Combatant user, List<Combatant> targets, RandomGenerator rng) {
        targeting().validate(targets);
        StatusEffect haste = StatusEffect.haste(DOUBLE_TURNS);
        user.afflict(haste);
        return new SkillResult(this, user, List.of(Hit.effect(user, haste)));
    }
}
