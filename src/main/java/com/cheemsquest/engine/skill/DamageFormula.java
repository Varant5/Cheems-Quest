package com.cheemsquest.engine.skill;

import com.cheemsquest.engine.attribute.CombatStats;
import com.cheemsquest.engine.attribute.DamageType;
import com.cheemsquest.engine.model.Combatant;
import com.cheemsquest.engine.model.StatusEffect;
import com.cheemsquest.engine.model.StatusType;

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
        return strike(user, target, multiplier, type, lucky, 0, rng);
    }

    static Hit strike(Combatant user, Combatant target, double multiplier, DamageType type, boolean lucky,
                      int critBonusPercent, RandomGenerator rng) {
        return strike(user, target, multiplier, type, lucky, critBonusPercent, 1.0, rng);
    }

    static Hit sweep(Combatant user, Combatant target, double multiplier, DamageType type, boolean lucky,
                     RandomGenerator rng) {
        return strike(user, target, multiplier, type, lucky, 0, multiplier, rng);
    }

    private static Hit strike(Combatant user, Combatant target, double multiplier, DamageType type, boolean lucky,
                              int critBonusPercent, double defenseFactor, RandomGenerator rng) {
        CombatStats attacker = user.getStats();
        CombatStats defender = target.getStats();
        int pumped = user.getStatuses().stream()
                .filter(effect -> effect.type() == StatusType.PUMPED)
                .mapToInt(StatusEffect::power)
                .sum();
        if (pumped > 0) {
            user.cure(StatusType.PUMPED);
            multiplier = multiplier * (100 + pumped) / 100;
        }
        boolean exposed = target.has(StatusType.VULNERABLE);
        if (exposed) {
            target.cure(StatusType.VULNERABLE);
        }
        if (!lucky && !exposed && rolls(defender.dodgePercent(), rng)) {
            return Hit.miss(target);
        }
        boolean crit = lucky || exposed || rolls(Math.min(100, attacker.critPercent() + critBonusPercent), rng);
        double finalMultiplier = crit ? multiplier * CRIT_MULTIPLIER : multiplier;
        int defense = (int) Math.round(defender.defense(type) * defenseFactor);
        int damage = compute(attacker.attack(type), finalMultiplier, defense, rng);
        return new Hit(target, target.takeDamage(damage), crit ? HitOutcome.CRITICAL : HitOutcome.HIT);
    }

    static boolean rolls(int percent, RandomGenerator rng) {
        return percent > 0 && rng.nextDouble() < percent / 100.0;
    }
}
