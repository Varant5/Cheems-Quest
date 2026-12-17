package com.cheemsquest.engine.skill;

import com.cheemsquest.engine.attribute.DamageType;
import com.cheemsquest.engine.attribute.Element;
import com.cheemsquest.engine.model.Combatant;
import com.cheemsquest.engine.model.StatusEffect;
import com.cheemsquest.engine.model.StatusType;

import java.util.List;
import java.util.Optional;
import java.util.random.RandomGenerator;

public class BrainFreeze implements Skill {

    static final double MULTIPLIER = 0.6;
    static final double FREEZE_CHANCE = 0.50;

    @Override
    public String code() {
        return "BRAIN_FREEZE";
    }

    @Override
    public String name() {
        return "Brain Freeze";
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
    public DamageType damageType() {
        return DamageType.MAGIC;
    }

    @Override
    public Optional<Element> element() {
        return Optional.of(Element.WATER);
    }

    @Override
    public int cost() {
        return 30;
    }

    @Override
    public SkillResult use(Combatant user, List<Combatant> targets, RandomGenerator rng) {
        targeting().validate(targets);
        Combatant target = targets.getFirst();

        Hit hit = DamageFormula.strike(this, user, target, MULTIPLIER, user.consumeLuck(), rng);
        if (!hit.outcome().dealsDamage() || !target.isAlive() || rng.nextDouble() >= FREEZE_CHANCE) {
            return new SkillResult(this, user, List.of(hit));
        }
        StatusEffect freeze = StatusEffect.stun(1);
        target.afflict(freeze);
        return new SkillResult(this, user, List.of(hit.inflicting(freeze)));
    }
}
