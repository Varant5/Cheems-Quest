package com.cheemsquest.engine.skill;

import com.cheemsquest.engine.model.Combatant;
import com.cheemsquest.engine.model.StatusEffect;
import com.cheemsquest.engine.model.StatusType;

import java.util.List;
import java.util.random.RandomGenerator;

public class InTheShadow implements Skill {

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
    public List<String> rankBonuses() {
        return List.of("+40% dodge", "hidden for 3 turns");
    }

    @Override
    public SkillResult use(Combatant user, List<Combatant> targets, RandomGenerator rng) {
        targeting().validate(targets);
        int rank = user.rankOf(code());
        StatusEffect hidden = StatusEffect.hidden(Ranks.of(rank, 2, 2, 3), Ranks.of(rank, 30, 40, 40));
        user.afflict(hidden);
        return new SkillResult(this, user, List.of(Hit.effect(user, hidden)));
    }
}
