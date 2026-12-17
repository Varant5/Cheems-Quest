package com.cheemsquest.engine.skill;

import com.cheemsquest.engine.model.Combatant;

import java.util.List;
import java.util.random.RandomGenerator;

public class Stonks implements Skill {

    static final double MULTIPLIER = 0.8;
    static final int GOLD_ON_KILL = 10;

    @Override
    public String code() {
        return "STONKS";
    }

    @Override
    public String name() {
        return "Stonks";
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

        boolean wasAlive = target.isAlive();
        Hit hit = DamageFormula.strike(user, target, MULTIPLIER, damageType(), user.consumeLuck(), rng);
        int gold = wasAlive && !target.isAlive() ? GOLD_ON_KILL : 0;
        return new SkillResult(this, user, List.of(hit), gold);
    }
}
