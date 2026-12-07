package com.cheemsquest.engine.skill;

import com.cheemsquest.engine.model.Combatant;

import java.util.List;
import java.util.random.RandomGenerator;

public class SneakyNibble implements Skill {

    static final double MULTIPLIER = 1.0;
    static final int CRIT_BONUS_PERCENT = 15;

    @Override
    public String code() {
        return "SNEAKY_NIBBLE";
    }

    @Override
    public String name() {
        return "Sneaky Nibble";
    }

    @Override
    public Targeting targeting() {
        return Targeting.SINGLE;
    }

    @Override
    public SkillResult use(Combatant user, List<Combatant> targets, RandomGenerator rng) {
        targeting().validate(targets);
        Hit hit = DamageFormula.strike(user, targets.getFirst(), MULTIPLIER, damageType(), user.consumeLuck(),
                CRIT_BONUS_PERCENT, rng);
        return new SkillResult(this, user, List.of(hit));
    }
}
