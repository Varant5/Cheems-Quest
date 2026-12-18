package com.cheemsquest.engine.skill;

import com.cheemsquest.engine.model.Combatant;

import java.util.List;
import java.util.random.RandomGenerator;

public class Stonks implements Skill {

    static final double MULTIPLIER = 0.8;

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
    public List<String> rankBonuses() {
        return List.of("+15 gold on a kill", "+20 gold on a kill");
    }

    @Override
    public SkillResult use(Combatant user, List<Combatant> targets, RandomGenerator rng) {
        targeting().validate(targets);
        Combatant target = targets.getFirst();
        boolean wasAlive = target.isAlive();
        Hit hit = DamageFormula.strike(this, user, target, MULTIPLIER, user.consumeLuck(), rng);
        int gold = wasAlive && !target.isAlive() ? Ranks.of(user.rankOf(code()), 10, 15, 20) : 0;
        return new SkillResult(this, user, List.of(hit), gold);
    }
}
