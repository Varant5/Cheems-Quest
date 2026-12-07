package com.cheemsquest.engine.skill;

import com.cheemsquest.engine.model.Combatant;

import java.util.List;
import java.util.random.RandomGenerator;

public class ManaNap implements Skill {

    static final int HEAL_PERCENT = 25;

    @Override
    public String code() {
        return "MANA_NAP";
    }

    @Override
    public String name() {
        return "Mana Nap";
    }

    @Override
    public Targeting targeting() {
        return Targeting.SELF;
    }

    @Override
    public SkillResult use(Combatant user, List<Combatant> targets, RandomGenerator rng) {
        targeting().validate(targets);
        int power = (user.getStats().maxHp() * HEAL_PERCENT + 99) / 100;
        return new SkillResult(this, user, List.of(new Hit(user, user.heal(power), HitOutcome.HEAL)));
    }
}
