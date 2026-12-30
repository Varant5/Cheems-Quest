package com.cheemsquest.engine.combat;

import com.cheemsquest.engine.model.Combatant;
import com.cheemsquest.engine.model.StatusType;
import com.cheemsquest.engine.random.WeightedTable;
import com.cheemsquest.engine.skill.Skill;
import com.cheemsquest.engine.skill.Targeting;

import java.util.Objects;
import java.util.function.Predicate;
import java.util.random.RandomGenerator;

public final class TacticalEnemyAi implements EnemyAi {

    static final double FINISH_THRESHOLD = 0.3;
    static final int FINISHER_BONUS = 3;

    private final WeightedTable<Skill> skills;

    public TacticalEnemyAi(WeightedTable<Skill> skills) {
        this.skills = Objects.requireNonNull(skills, "skills");
    }

    @Override
    public Skill chooseSkill(Combatant enemy, Combatant target, RandomGenerator rng) {
        return chooseSkill(enemy, target, skill -> true, rng);
    }

    @Override
    public Skill chooseSkill(Combatant enemy, Combatant target, Predicate<Skill> usable, RandomGenerator rng) {
        return pick(enemy, target, usable, rng, target::has);
    }

    @Override
    public Skill plan(Combatant enemy, Combatant target, Predicate<Skill> usable, RandomGenerator rng) {
        return pick(enemy, target, usable, rng, target::keeps);
    }

    private Skill pick(Combatant enemy, Combatant target, Predicate<Skill> usable, RandomGenerator rng,
                       Predicate<StatusType> afflicted) {
        WeightedTable.Builder<Skill> tactical = WeightedTable.builder();
        WeightedTable.Builder<Skill> fallback = WeightedTable.builder();
        boolean anyTactical = false;
        boolean anyUsable = false;
        for (WeightedTable.Entry<Skill> entry : skills.entries()) {
            if (!usable.test(entry.value())) {
                continue;
            }
            fallback.add(entry.value(), entry.weight());
            anyUsable = true;
            int weight = entry.value().usefulFor(enemy) ? weight(entry.value(), entry.weight(), target, afflicted) : 0;
            if (weight > 0) {
                tactical.add(entry.value(), weight);
                anyTactical = true;
            }
        }
        if (anyTactical) {
            return tactical.build().pick(rng);
        }
        return anyUsable ? fallback.build().pick(rng) : skills.pick(rng);
    }

    static int weight(Skill skill, int baseWeight, Combatant target) {
        return weight(skill, baseWeight, target, target::has);
    }

    static int weight(Skill skill, int baseWeight, Combatant target, Predicate<StatusType> afflicted) {
        if (skill.targeting() == Targeting.ALL_ENEMIES) {
            return 0;
        }
        if (skill.inflicts().filter(afflicted).isPresent() || !skill.worksOn(target)) {
            return 0;
        }
        if (skill.finisher() && target.getHp() <= target.getStats().maxHp() * FINISH_THRESHOLD) {
            return baseWeight * FINISHER_BONUS;
        }
        return baseWeight;
    }
}
