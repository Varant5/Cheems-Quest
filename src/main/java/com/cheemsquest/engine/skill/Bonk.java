package com.cheemsquest.engine.skill;

import com.cheemsquest.engine.model.Combatant;

import java.util.List;
import java.util.random.RandomGenerator;

public class Bonk implements Skill {

    static final double MULTIPLIER = 1.0;

    @Override
    public String code() {
        return "BONK";
    }

    @Override
    public String name() {
        return "Bonk";
    }

    @Override
    public Targeting targeting() {
        return Targeting.SINGLE;
    }

    @Override
    public double rankMultiplier(int rank) {
        return 1.0 + BASIC_RANK_DAMAGE_BONUS * (rank - 1);
    }

    @Override
    public List<String> rankBonuses() {
        return List.of("+5% crit", "+10% crit");
    }

    @Override
    public SkillResult use(Combatant user, List<Combatant> targets, RandomGenerator rng) {
        targeting().validate(targets);
        int critBonus = Ranks.of(user.rankOf(code()), 0, 5, 10);
        Hit hit = DamageFormula.strike(this, user, targets.getFirst(), MULTIPLIER, user.consumeLuck(), critBonus, rng);
        return new SkillResult(this, user, List.of(hit));
    }
}
