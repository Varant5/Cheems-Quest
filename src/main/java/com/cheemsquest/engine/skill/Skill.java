package com.cheemsquest.engine.skill;

import com.cheemsquest.engine.attribute.DamageType;
import com.cheemsquest.engine.attribute.Element;
import com.cheemsquest.engine.item.GearRequirement;
import com.cheemsquest.engine.model.Combatant;
import com.cheemsquest.engine.model.Perk;
import com.cheemsquest.engine.model.StatusType;

import java.util.List;
import java.util.Optional;
import java.util.random.RandomGenerator;

public interface Skill {

    double RANK_DAMAGE_BONUS = 0.10;
    double BASIC_RANK_DAMAGE_BONUS = 0.05;

    String code();

    String name();

    Targeting targeting();

    /**
     *
     * @param targets {@link Targeting#SINGLE},
     *                {@link Targeting#ALL_ENEMIES}
     */
    SkillResult use(Combatant user, List<Combatant> targets, RandomGenerator rng);

    default Optional<StatusType> inflicts() {
        return Optional.empty();
    }

    default Optional<StatusType> blockedBy() {
        return Optional.empty();
    }

    default Optional<GearRequirement> requires() {
        return Optional.empty();
    }

    default boolean finisher() {
        return false;
    }

    default DamageType damageType() {
        return DamageType.PHYSICAL;
    }

    default Optional<Element> element() {
        return Optional.empty();
    }

    default int penetrationPercent() {
        return 0;
    }

    default int penetrationPercent(int rank) {
        return penetrationPercent();
    }

    default boolean worksOn(Combatant target) {
        return true;
    }

    default boolean usefulFor(Combatant user) {
        return true;
    }

    default int cost() {
        return 0;
    }

    default int cost(int rank) {
        return cost();
    }

    default int costFor(Combatant user) {
        return cost(user.rankOf(code()), user.perk(Perk.SPELL_DISCOUNT));
    }

    default int cost(int rank, int spellDiscountPercent) {
        int base = cost(rank);
        if (element().isEmpty()) {
            return base;
        }
        return base - base * Math.min(100, spellDiscountPercent) / 100;
    }

    default List<String> rankBonuses() {
        return List.of();
    }

    default double rankMultiplier(int rank) {
        return 1.0 + RANK_DAMAGE_BONUS * (rank - 1);
    }

    default int cooldown() {
        return 0;
    }

    default boolean extraAction() {
        return false;
    }

    default Optional<String> summons() {
        return Optional.empty();
    }
}
