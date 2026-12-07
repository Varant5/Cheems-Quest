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
    public SkillResult use(Combatant user, List<Combatant> targets, RandomGenerator rng) {
        targeting().validate(targets);

        boolean lucky = user.consumeLuck();
        double multiplier = lucky ? MULTIPLIER * DamageFormula.CRIT_MULTIPLIER : MULTIPLIER;
        HitOutcome outcome = lucky ? HitOutcome.CRITICAL : HitOutcome.HIT;
        List<Hit> hits = targets.stream()
                .filter(Combatant::isAlive)
                .map(target -> {
                    int damage = DamageFormula.compute(
                            user.getStats().physicalAttack(), multiplier, target.getStats().physicalDefense(), rng);
                    return new Hit(target, target.takeDamage(damage), outcome);
                })
                .toList();
        return new SkillResult(this, user, hits);
    }
}
