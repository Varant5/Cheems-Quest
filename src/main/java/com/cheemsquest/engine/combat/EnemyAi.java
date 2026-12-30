package com.cheemsquest.engine.combat;

import com.cheemsquest.engine.model.Combatant;
import com.cheemsquest.engine.skill.Skill;

import java.util.Optional;
import java.util.function.Predicate;
import java.util.random.RandomGenerator;

@FunctionalInterface
public interface EnemyAi {

    Skill chooseSkill(Combatant enemy, Combatant target, RandomGenerator rng);

    default Skill chooseSkill(Combatant enemy, Combatant target, Predicate<Skill> usable, RandomGenerator rng) {
        return chooseSkill(enemy, target, rng);
    }

    default Skill plan(Combatant enemy, Combatant target, Predicate<Skill> usable, RandomGenerator rng) {
        return chooseSkill(enemy, target, usable, rng);
    }

    default Optional<String> phaseShift(Combatant enemy, int hpAtRoundStart) {
        return Optional.empty();
    }
}
