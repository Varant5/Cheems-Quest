package com.cheemsquest.engine.skill;

import com.cheemsquest.engine.attribute.DamageType;
import com.cheemsquest.engine.attribute.Element;
import com.cheemsquest.engine.item.GearRequirement;
import com.cheemsquest.engine.model.Combatant;
import com.cheemsquest.engine.model.StatusType;

import java.util.List;
import java.util.Optional;
import java.util.random.RandomGenerator;

public interface Skill {

    double RANK_DAMAGE_BONUS = 0.15;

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

    default boolean worksOn(Combatant target) {
        return true;
    }

    default boolean usefulFor(Combatant user) {
        return true;
    }

    default int cost() {
        return 0;
    }

    default int costFor(Combatant user) {
        return cost();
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
