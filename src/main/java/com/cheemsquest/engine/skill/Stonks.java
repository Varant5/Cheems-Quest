package com.cheemsquest.engine.skill;

import com.cheemsquest.engine.model.Combatant;

import java.util.List;
import java.util.random.RandomGenerator;

public class Stonks implements Skill {

    static final double MULTIPLIER = 0.8;
    static final double CRIT_CHANCE = 0.10;
    static final int GOLD_ON_KILL = 10;

    @Override
    public String code() {
        return "STONKS";
    }

    @Override
    public String name() {
        return "Stonks";
    }

    @Override
    public Targeting targeting() {
        return Targeting.SINGLE;
    }

    @Override
    public SkillResult use(Combatant user, List<Combatant> targets, RandomGenerator rng) {
        targeting().validate(targets);
        Combatant target = targets.getFirst();

        boolean crit = user.consumeLuck() || rng.nextDouble() < CRIT_CHANCE + user.getCritBonus();
        double multiplier = crit ? MULTIPLIER * DamageFormula.CRIT_MULTIPLIER : MULTIPLIER;
        int damage = DamageFormula.compute(user.getStats().physicalAttack(), multiplier, target.getStats().physicalDefense(), rng);

        boolean wasAlive = target.isAlive();
        int dealt = target.takeDamage(damage);
        int gold = wasAlive && !target.isAlive() ? GOLD_ON_KILL : 0;
        HitOutcome outcome = crit ? HitOutcome.CRITICAL : HitOutcome.HIT;
        return new SkillResult(this, user, List.of(new Hit(target, dealt, outcome)), gold);
    }
}
