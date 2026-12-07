package com.cheemsquest.engine.skill;

import com.cheemsquest.engine.attribute.CombatStats;
import com.cheemsquest.engine.attribute.DamageType;
import com.cheemsquest.engine.model.Combatant;

import java.util.random.RandomGenerator;

final class DamageFormula {

    static final double VARIANCE = 0.10;
    static final double CRIT_MULTIPLIER = 1.5;

    private DamageFormula() {
    }

    static int compute(int attack, double multiplier, int defense, RandomGenerator rng) {
        double roll = 1.0 - VARIANCE + rng.nextDouble() * 2 * VARIANCE;
        long raw = Math.round(attack * multiplier * roll) - defense;
        return (int) Math.max(1, raw);
    }

    static Hit strike(Combatant user, Combatant target, double multiplier, DamageType type, boolean lucky,
                      RandomGenerator rng) {
        CombatStats attacker = user.getStats();
        CombatStats defender = target.getStats();
        if (!lucky && rolls(defender.dodgePercent(), rng)) {
            return Hit.miss(target);
        }
        boolean crit = lucky || rolls(attacker.critPercent(), rng);
        double finalMultiplier = crit ? multiplier * CRIT_MULTIPLIER : multiplier;
        int damage = compute(attacker.attack(type), finalMultiplier, defender.defense(type), rng);
        return new Hit(target, target.takeDamage(damage), crit ? HitOutcome.CRITICAL : HitOutcome.HIT);
    }

    static boolean rolls(int percent, RandomGenerator rng) {
        return percent > 0 && rng.nextDouble() < percent / 100.0;
    }
}
