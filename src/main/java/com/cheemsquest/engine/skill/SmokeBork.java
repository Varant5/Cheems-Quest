package com.cheemsquest.engine.skill;

import com.cheemsquest.engine.model.Combatant;
import com.cheemsquest.engine.model.StatusEffect;
import com.cheemsquest.engine.model.StatusType;

import java.util.List;
import java.util.Optional;
import java.util.random.RandomGenerator;

public class SmokeBork implements Skill {

    static final double MULTIPLIER = 0.5;
    static final double STUN_CHANCE = 0.30;

    @Override
    public String code() {
        return "SMOKE_BORK";
    }

    @Override
    public String name() {
        return "Smoke Bork";
    }

    @Override
    public Targeting targeting() {
        return Targeting.ALL_ENEMIES;
    }

    @Override
    public Optional<StatusType> inflicts() {
        return Optional.of(StatusType.STUN);
    }

    @Override
    public int cost() {
        return 30;
    }

    @Override
    public SkillResult use(Combatant user, List<Combatant> targets, RandomGenerator rng) {
        targeting().validate(targets);
        boolean lucky = user.consumeLuck();
        List<Hit> hits = targets.stream()
                .filter(Combatant::isAlive)
                .map(target -> {
                    Hit hit = DamageFormula.sweep(user, target, MULTIPLIER, damageType(), lucky, rng);
                    if (!hit.outcome().dealsDamage() || !target.isAlive() || rng.nextDouble() >= STUN_CHANCE) {
                        return hit;
                    }
                    StatusEffect stun = StatusEffect.stun(1);
                    target.afflict(stun);
                    return hit.inflicting(stun);
                })
                .toList();
        return new SkillResult(this, user, hits);
    }
}
