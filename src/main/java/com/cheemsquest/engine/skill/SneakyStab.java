package com.cheemsquest.engine.skill;

import com.cheemsquest.engine.model.Combatant;
import com.cheemsquest.engine.model.StatusType;

import java.util.List;
import java.util.random.RandomGenerator;

public class SneakyStab implements Skill {

    static final double MULTIPLIER = 1.0;

    @Override
    public String code() {
        return "SNEAKY_STAB";
    }

    @Override
    public String name() {
        return "Sneaky Stab";
    }

    @Override
    public Targeting targeting() {
        return Targeting.SINGLE;
    }

    @Override
    public int cost() {
        return 20;
    }

    @Override
    public List<String> rankBonuses() {
        return List.of("+30% crit", "2.0x from hiding");
    }

    @Override
    public SkillResult use(Combatant user, List<Combatant> targets, RandomGenerator rng) {
        targeting().validate(targets);
        int rank = user.rankOf(code());
        double multiplier = user.has(StatusType.HIDDEN) ? Ranks.of(rank, 1.5, 1.5, 2.0) : MULTIPLIER;
        int critBonus = Ranks.of(rank, 20, 30, 30);
        user.cure(StatusType.HIDDEN);
        Hit hit = DamageFormula.strike(this, user, targets.getFirst(), multiplier, user.consumeLuck(), critBonus,
                rng);
        return new SkillResult(this, user, List.of(hit));
    }
}
