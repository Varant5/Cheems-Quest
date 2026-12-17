package com.cheemsquest.engine.skill;

import com.cheemsquest.engine.model.Combatant;
import com.cheemsquest.engine.model.StatusType;

import java.util.List;
import java.util.random.RandomGenerator;

public class Backstab implements Skill {

    static final double MULTIPLIER = 1.0;
    static final double COMBO_MULTIPLIER = 1.7;

    @Override
    public String code() {
        return "BACKSTAB";
    }

    @Override
    public String name() {
        return "Backstab";
    }

    @Override
    public Targeting targeting() {
        return Targeting.SINGLE;
    }

    @Override
    public int cost() {
        return 25;
    }

    @Override
    public SkillResult use(Combatant user, List<Combatant> targets, RandomGenerator rng) {
        targeting().validate(targets);
        Combatant target = targets.getFirst();

        boolean weakened = target.has(StatusType.STUN) || target.has(StatusType.POISON) || target.has(StatusType.BLEED);
        double multiplier = weakened ? COMBO_MULTIPLIER : MULTIPLIER;
        Hit hit = DamageFormula.strike(user, target, multiplier, damageType(), user.consumeLuck(), rng);
        return new SkillResult(this, user, List.of(hit));
    }
}
