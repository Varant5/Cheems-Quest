package com.cheemsquest.engine.skill;

import com.cheemsquest.engine.attribute.CombatStats;
import com.cheemsquest.engine.attribute.DamageType;
import com.cheemsquest.engine.attribute.Element;
import com.cheemsquest.engine.model.Combatant;
import com.cheemsquest.engine.model.StatusEffect;
import com.cheemsquest.engine.model.StatusType;

import java.util.Objects;
import java.util.Optional;
import java.util.random.RandomGenerator;

final class DamageFormula {

    static final double VARIANCE = 0.10;
    static final double CRIT_MULTIPLIER = 1.5;

    record Attack(DamageType type, Optional<Element> element, int penetrationPercent) {

        Attack {
            Objects.requireNonNull(type, "type");
            Objects.requireNonNull(element, "element");
            if (penetrationPercent < 0 || penetrationPercent > 100) {
                throw new IllegalArgumentException("penetration must be in [0, 100], got " + penetrationPercent);
            }
        }

        static Attack plain(DamageType type) {
            return new Attack(type, Optional.empty(), 0);
        }

        static Attack of(Skill skill) {
            return new Attack(skill.damageType(), skill.element(), skill.penetrationPercent());
        }
    }

    private DamageFormula() {
    }

    static int compute(int attack, double multiplier, int defense, RandomGenerator rng) {
        double roll = 1.0 - VARIANCE + rng.nextDouble() * 2 * VARIANCE;
        long raw = Math.round(attack * multiplier * roll) - defense;
        return (int) Math.max(1, raw);
    }

    static int effectiveDefense(int defense, double defenseFactor, int penetrationPercent) {
        return (int) Math.round(defense * defenseFactor * (100 - penetrationPercent) / 100.0);
    }

    static int effectiveResistance(int resistance, int penetrationPercent) {
        return resistance > 0 ? resistance * (100 - penetrationPercent) / 100 : resistance;
    }

    static int applyResistance(int damage, int resistance) {
        return (int) Math.max(1, Math.round(damage * (100 - resistance) / 100.0));
    }

    static Hit strike(Combatant user, Combatant target, double multiplier, DamageType type, boolean lucky,
                      RandomGenerator rng) {
        return strike(user, target, multiplier, Attack.plain(type), lucky, 0, 1.0, rng);
    }

    static Hit strike(Combatant user, Combatant target, double multiplier, DamageType type, boolean lucky,
                      int critBonusPercent, RandomGenerator rng) {
        return strike(user, target, multiplier, Attack.plain(type), lucky, critBonusPercent, 1.0, rng);
    }

    static Hit sweep(Combatant user, Combatant target, double multiplier, DamageType type, boolean lucky,
                     RandomGenerator rng) {
        return strike(user, target, multiplier, Attack.plain(type), lucky, 0, multiplier, rng);
    }

    static Hit strike(Skill skill, Combatant user, Combatant target, double multiplier, boolean lucky,
                      RandomGenerator rng) {
        return strike(user, target, multiplier, Attack.of(skill), lucky, 0, 1.0, rng);
    }

    static Hit strike(Skill skill, Combatant user, Combatant target, double multiplier, boolean lucky,
                      int critBonusPercent, RandomGenerator rng) {
        return strike(user, target, multiplier, Attack.of(skill), lucky, critBonusPercent, 1.0, rng);
    }

    static Hit sweep(Skill skill, Combatant user, Combatant target, double multiplier, boolean lucky,
                     RandomGenerator rng) {
        return strike(user, target, multiplier, Attack.of(skill), lucky, 0, multiplier, rng);
    }

    static Hit strike(Combatant user, Combatant target, double multiplier, Attack attack, boolean lucky,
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
        int defense = effectiveDefense(defender.defense(attack.type()), defenseFactor, attack.penetrationPercent());
        int damage = compute(attacker.attack(attack.type()), finalMultiplier, defense, rng);
        if (attack.element().isPresent()) {
            int resistance = effectiveResistance(defender.resistances().of(attack.element().get()),
                    attack.penetrationPercent());
            damage = applyResistance(damage, resistance);
        }
        return new Hit(target, target.takeDamage(damage), crit ? HitOutcome.CRITICAL : HitOutcome.HIT);
    }

    static boolean rolls(int percent, RandomGenerator rng) {
        return percent > 0 && rng.nextDouble() < percent / 100.0;
    }
}
