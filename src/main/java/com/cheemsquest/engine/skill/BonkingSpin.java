package com.cheemsquest.engine.skill;

import com.cheemsquest.engine.model.Combatant;

import java.util.List;
import java.util.random.RandomGenerator;

public class BonkingSpin implements Skill {

    static final double MULTIPLIER = 0.6;

    @Override
    public String code() {
        return "BONKING_SPIN";
    }

    @Override
    public String name() {
        return "Bonking Spin";
    }

    @Override
    public Targeting targeting() {
        return Targeting.ALL_ENEMIES;
    }

    @Override
    public int cost() {
        return 30;
    }

    @Override
    public int cost(int rank) {
        return Ranks.of(rank, 30, 25, 20);
    }

    @Override
    public List<String> rankBonuses() {
        return List.of("costs 25", "costs 20");
    }

    @Override
    public SkillResult use(Combatant user, List<Combatant> targets, RandomGenerator rng) {
        targeting().validate(targets);
        boolean lucky = user.consumeLuck();
        List<Hit> hits = targets.stream()
                .filter(Combatant::isAlive)
                .map(target -> DamageFormula.sweep(this, user, target, MULTIPLIER, lucky, rng))
                .toList();
        return new SkillResult(this, user, hits);
    }
}
