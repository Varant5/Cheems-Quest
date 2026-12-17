package com.cheemsquest.engine.skill;

import com.cheemsquest.engine.model.Combatant;
import com.cheemsquest.engine.model.StatusEffect;
import com.cheemsquest.engine.model.StatusType;

import java.util.List;
import java.util.Optional;
import java.util.random.RandomGenerator;

public class Shank implements Skill {

    static final double MULTIPLIER = 0.7;
    static final int BLEED_TURNS = 3;
    static final int MIN_BLEED_DAMAGE = 2;

    @Override
    public String code() {
        return "SHANK";
    }

    @Override
    public String name() {
        return "Shank";
    }

    @Override
    public Targeting targeting() {
        return Targeting.SINGLE;
    }

    @Override
    public Optional<StatusType> inflicts() {
        return Optional.of(StatusType.BLEED);
    }

    @Override
    public int cost() {
        return 20;
    }

    @Override
    public SkillResult use(Combatant user, List<Combatant> targets, RandomGenerator rng) {
        targeting().validate(targets);
        Combatant target = targets.getFirst();
        Hit hit = DamageFormula.strike(user, target, MULTIPLIER, damageType(), user.consumeLuck(), rng);
        if (!hit.outcome().dealsDamage() || !target.isAlive()) {
            return new SkillResult(this, user, List.of(hit));
        }
        target.afflict(StatusEffect.bleed(BLEED_TURNS,
                Math.max(MIN_BLEED_DAMAGE, user.getStats().attack(damageType()) / 5)));
        StatusEffect bleeding = target.getStatuses().stream()
                .filter(effect -> effect.type() == StatusType.BLEED)
                .findFirst()
                .orElseThrow();
        return new SkillResult(this, user, List.of(hit.inflicting(bleeding)));
    }
}
