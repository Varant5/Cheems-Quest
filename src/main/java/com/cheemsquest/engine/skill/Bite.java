package com.cheemsquest.engine.skill;

import com.cheemsquest.engine.model.Combatant;

import java.util.List;
import java.util.random.RandomGenerator;

public class Bite implements Skill {

    static final double MULTIPLIER = 1.6;

    @Override
    public String code() {
        return "BITE";
    }

    @Override
    public String name() {
        return "Bite";
    }

    @Override
    public Targeting targeting() {
        return Targeting.SINGLE;
    }

    @Override
    public boolean finisher() {
        return true;
    }

    @Override
    public int cost() {
        return 20;
    }

    @Override
    public List<String> rankBonuses() {
        return List.of("misses only 20%", "misses only 10%");
    }

    static double missChance(int rank) {
        return Ranks.of(rank, 0.30, 0.20, 0.10);
    }

    @Override
    public SkillResult use(Combatant user, List<Combatant> targets, RandomGenerator rng) {
        targeting().validate(targets);
        Combatant target = targets.getFirst();
        boolean lucky = user.consumeLuck();
        if (!lucky && rng.nextDouble() < missChance(user.rankOf(code()))) {
            return new SkillResult(this, user, List.of(Hit.miss(target)));
        }
        Hit hit = DamageFormula.strike(this, user, target, MULTIPLIER, lucky, rng);
        return new SkillResult(this, user, List.of(hit));
    }
}
