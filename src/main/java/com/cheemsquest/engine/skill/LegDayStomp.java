package com.cheemsquest.engine.skill;

import com.cheemsquest.engine.model.Combatant;
import com.cheemsquest.engine.model.StatusEffect;
import com.cheemsquest.engine.model.StatusType;

import java.util.List;
import java.util.Optional;
import java.util.random.RandomGenerator;

public class LegDayStomp implements Skill {

    static final double MULTIPLIER = 1.4;
    static final double STUN_CHANCE = 0.4;

    @Override
    public String code() {
        return "LEG_DAY_STOMP";
    }

    @Override
    public String name() {
        return "Leg Day Stomp";
    }

    @Override
    public Targeting targeting() {
        return Targeting.SINGLE;
    }

    @Override
    public Optional<StatusType> inflicts() {
        return Optional.of(StatusType.STUN);
    }

    @Override
    public SkillResult use(Combatant user, List<Combatant> targets, RandomGenerator rng) {
        targeting().validate(targets);
        Combatant target = targets.getFirst();
        Hit hit = DamageFormula.strike(user, target, MULTIPLIER, damageType(), user.consumeLuck(), rng);
        if (!hit.outcome().dealsDamage() || !target.isAlive() || rng.nextDouble() >= STUN_CHANCE) {
            return new SkillResult(this, user, List.of(hit));
        }
        StatusEffect stun = StatusEffect.stun(1);
        target.afflict(stun);
        return new SkillResult(this, user, List.of(hit.inflicting(stun)));
    }
}
