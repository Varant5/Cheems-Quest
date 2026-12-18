package com.cheemsquest.engine.skill;

import com.cheemsquest.engine.model.Combatant;
import com.cheemsquest.engine.model.StatusType;

import java.util.List;
import java.util.random.RandomGenerator;

public class SneakyStab implements Skill {

    static final double MULTIPLIER = 1.0;
    static final double HIDDEN_MULTIPLIER = 1.5;
    static final int CRIT_BONUS = 20;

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
    public SkillResult use(Combatant user, List<Combatant> targets, RandomGenerator rng) {
        targeting().validate(targets);
        double multiplier = user.has(StatusType.HIDDEN) ? HIDDEN_MULTIPLIER : MULTIPLIER;
        user.cure(StatusType.HIDDEN);
        Hit hit = DamageFormula.strike(this, user, targets.getFirst(), multiplier, user.consumeLuck(), CRIT_BONUS,
                rng);
        return new SkillResult(this, user, List.of(hit));
    }
}
