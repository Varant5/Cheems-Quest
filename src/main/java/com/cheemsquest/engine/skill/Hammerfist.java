package com.cheemsquest.engine.skill;

import com.cheemsquest.engine.model.Combatant;
import com.cheemsquest.engine.model.StatusEffect;
import com.cheemsquest.engine.model.StatusType;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import java.util.random.RandomGenerator;

public class Hammerfist implements Skill {

    static final double MULTIPLIER = 1.7;
    static final double STUN_CHANCE = 0.5;

    @Override
    public String code() {
        return "HAMMERFIST";
    }

    @Override
    public String name() {
        return "Hammerfist";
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
        List<Hit> hits = new ArrayList<>();
        Hit hit = DamageFormula.strike(user, target, MULTIPLIER, damageType(), user.consumeLuck(), rng);
        if (hit.outcome().dealsDamage() && target.isAlive() && rng.nextDouble() < STUN_CHANCE) {
            StatusEffect stun = StatusEffect.stun(1);
            target.afflict(stun);
            hit = hit.inflicting(stun);
        }
        hits.add(hit);
        StatusEffect exhausted = StatusEffect.stun(1);
        StatusEffect exposed = StatusEffect.vulnerable();
        user.afflict(exhausted);
        user.afflict(exposed);
        hits.add(Hit.effect(user, exhausted));
        hits.add(Hit.effect(user, exposed));
        return new SkillResult(this, user, hits);
    }
}
