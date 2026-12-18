package com.cheemsquest.engine.skill;

import com.cheemsquest.engine.model.Combatant;
import com.cheemsquest.engine.model.StatusEffect;
import com.cheemsquest.engine.model.StatusType;

import java.util.List;
import java.util.random.RandomGenerator;

public class FastAttack implements Skill {

    static final double MULTIPLIER = 0.7;

    @Override
    public String code() {
        return "FAST_ATTACK";
    }

    @Override
    public String name() {
        return "Fast Attack";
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
    public boolean usefulFor(Combatant user) {
        return !user.has(StatusType.HASTE);
    }

    @Override
    public SkillResult use(Combatant user, List<Combatant> targets, RandomGenerator rng) {
        targeting().validate(targets);
        Hit hit = DamageFormula.strike(this, user, targets.getFirst(), MULTIPLIER, user.consumeLuck(), rng);
        StatusEffect haste = StatusEffect.haste(1);
        user.afflict(haste);
        return new SkillResult(this, user, List.of(hit, Hit.effect(user, haste)));
    }
}
