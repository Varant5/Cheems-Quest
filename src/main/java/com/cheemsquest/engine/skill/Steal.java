package com.cheemsquest.engine.skill;

import com.cheemsquest.engine.model.Combatant;
import com.cheemsquest.engine.model.StatusEffect;
import com.cheemsquest.engine.model.StatusType;

import java.util.List;
import java.util.random.RandomGenerator;

public class Steal implements Skill {

    static final double MULTIPLIER = 0.8;

    @Override
    public String code() {
        return "STEAL";
    }

    @Override
    public String name() {
        return "Steal";
    }

    @Override
    public Targeting targeting() {
        return Targeting.SINGLE;
    }

    @Override
    public int cost() {
        return 15;
    }

    @Override
    public List<String> rankBonuses() {
        return List.of("steals 50% more gold", "steals twice the gold");
    }

    @Override
    public SkillResult use(Combatant user, List<Combatant> targets, RandomGenerator rng) {
        targeting().validate(targets);
        Combatant target = targets.getFirst();
        Hit hit = DamageFormula.strike(this, user, target, MULTIPLIER, user.consumeLuck(), rng);
        if (!hit.outcome().dealsDamage() || target.has(StatusType.ROBBED)) {
            return new SkillResult(this, user, List.of(hit));
        }
        StatusEffect robbed = StatusEffect.robbed();
        target.afflict(robbed);
        return new SkillResult(this, user, List.of(hit.inflicting(robbed)));
    }
}
