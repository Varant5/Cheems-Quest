package com.cheemsquest.engine.skill;

import com.cheemsquest.engine.attribute.CombatStats;
import com.cheemsquest.engine.attribute.DamageType;
import com.cheemsquest.engine.attribute.Element;
import com.cheemsquest.engine.model.Combatant;
import com.cheemsquest.engine.model.Perk;
import com.cheemsquest.engine.model.StatusEffect;
import com.cheemsquest.engine.model.StatusType;

import java.util.Objects;
import java.util.Optional;
import java.util.random.RandomGenerator;

final class DamageFormula {

    static final double VARIANCE = 0.10;
    static final double CRIT_MULTIPLIER = 1.5;
    static final int MAX_DODGE = 95;
    static final int FROST_AURA_TURNS = 2;
    static final int FROST_AURA_SLOW = 30;

    record Attack(DamageType type, Optional<Element> element, int penetrationPercent, double rankMultiplier) {

        Attack {
            Objects.requireNonNull(type, "type");
            Objects.requireNonNull(element, "element");
            if (penetrationPercent < 0 || penetrationPercent > 100) {
                throw new IllegalArgumentException("penetration must be in [0, 100], got " + penetrationPercent);
            }
            if (rankMultiplier <= 0) {
                throw new IllegalArgumentException("rank multiplier must be positive, got " + rankMultiplier);
            }
        }

        static Attack plain(DamageType type) {
            return new Attack(type, Optional.empty(), 0, 1.0);
        }

        static Attack of(Skill skill, Combatant user) {
            int rank = user.rankOf(skill.code());
            return new Attack(skill.damageType(), skill.element(), skill.penetrationPercent(rank),
                    skill.rankMultiplier(rank));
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
        return strike(user, target, multiplier, Attack.of(skill, user), lucky, 0, 1.0, rng);
    }

    static Hit strike(Skill skill, Combatant user, Combatant target, double multiplier, boolean lucky,
                      int critBonusPercent, RandomGenerator rng) {
        return strike(user, target, multiplier, Attack.of(skill, user), lucky, critBonusPercent, 1.0, rng);
    }

    static Hit sweep(Skill skill, Combatant user, Combatant target, double multiplier, boolean lucky,
                     RandomGenerator rng) {
        return strike(user, target, multiplier, Attack.of(skill, user), lucky, 0, multiplier, rng);
    }

    static Hit strike(Combatant user, Combatant target, double multiplier, Attack attack, boolean lucky,
                      int critBonusPercent, double defenseFactor, RandomGenerator rng) {
        CombatStats attacker = user.getStats();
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
        multiplier = multiplier * (100 + user.power(StatusType.RAGE)) / 100;
        multiplier = multiplier * (100 + user.damageBonus(attack.type())) / 100;
        if (attack.element().isPresent()) {
            multiplier = multiplier * (100 + user.elementBonus(attack.element().get())) / 100;
        }
        multiplier = multiplier * attack.rankMultiplier();
        if (!lucky && !exposed && rolls(dodgeChance(target), rng)) {
            return Hit.miss(target);
        }
        boolean crit = lucky || exposed || rolls(Math.min(100, attacker.critPercent() + critBonusPercent), rng);
        double finalMultiplier = crit ? multiplier * CRIT_MULTIPLIER : multiplier;
        int defense = effectiveDefense(defenseOf(target, attack.type()), defenseFactor, attack.penetrationPercent());
        int damage = compute(attacker.attack(attack.type()), finalMultiplier, defense, rng);
        Reaction reaction = null;
        if (attack.element().isPresent()) {
            Element element = attack.element().get();
            int resistance = effectiveResistance(resistanceOf(target, element), attack.penetrationPercent());
            damage = applyResistance(damage, resistance);
            reaction = Reaction.between(element, target).orElse(null);
            if (reaction != null) {
                damage = (int) Math.max(1, Math.round(damage * reaction.damageFactor()));
                damage = boosted(damage, user.perk(Perk.REACTION_BOOST));
            }
        }
        damage = shielded(target, damage);
        Hit hit = new Hit(target, target.takeDamage(damage), crit ? HitOutcome.CRITICAL : HitOutcome.HIT, null,
                reaction);
        if (reaction != null && target.isAlive()) {
            reaction.unfold(user, target);
        }
        if (attack.type() == DamageType.PHYSICAL && hit.outcome().dealsDamage() && user.isAlive()
                && rolls(target.perk(Perk.FROST_AURA), rng)) {
            user.afflict(StatusEffect.slow(FROST_AURA_TURNS, FROST_AURA_SLOW));
        }
        return hit;
    }

    static int dodgeChance(Combatant target) {
        int dodge = target.getStats().dodgePercent() + target.power(StatusType.HIDDEN);
        int slowed = dodge * (100 - target.power(StatusType.SLOW)) / 100;
        return Math.min(MAX_DODGE, slowed);
    }

    static int defenseOf(Combatant target, DamageType type) {
        int defense = target.getStats().defense(type);
        return type == DamageType.PHYSICAL ? defense * (100 - target.power(StatusType.ARMOR_SHRED)) / 100 : defense;
    }

    static int resistanceOf(Combatant target, Element element) {
        int resistance = target.getStats().resistances().of(element);
        return resistance > 0 ? resistance * (100 - target.power(StatusType.MELTED)) / 100 : resistance;
    }

    static int shielded(Combatant target, int damage) {
        int cut = target.power(StatusType.PROTECTED);
        return cut == 0 ? damage : (int) Math.max(1, Math.round(damage * (100 - cut) / 100.0));
    }

    static int boosted(int damage, int percent) {
        return percent <= 0 ? damage : (int) Math.max(1, Math.round(damage * (100 + percent) / 100.0));
    }

    static boolean rolls(int percent, RandomGenerator rng) {
        return percent > 0 && rng.nextDouble() < percent / 100.0;
    }
}
