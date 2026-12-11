package com.cheemsquest.engine.skill;

import com.cheemsquest.engine.model.Combatant;
import com.cheemsquest.engine.model.StatusEffect;
import com.cheemsquest.engine.model.StatusType;

import java.util.List;
import java.util.Optional;
import java.util.random.RandomGenerator;

public class FlashingLight implements Skill {

    @Override
    public String code() {
        return "FLASHING_LIGHT";
    }

    @Override
    public String name() {
        return "Flashing Light";
    }

    @Override
    public Targeting targeting() {
        return Targeting.SINGLE;
    }

    @Override
    public Optional<StatusType> inflicts() {
        return Optional.of(StatusType.BLIND);
    }

    @Override
    public boolean worksOn(Combatant target) {
        return !target.has(StatusType.SHADES);
    }

    @Override
    public SkillResult use(Combatant user, List<Combatant> targets, RandomGenerator rng) {
        targeting().validate(targets);
        Combatant target = targets.getFirst();
        if (!worksOn(target)) {
            return new SkillResult(this, user, List.of(Hit.miss(target)));
        }
        StatusEffect blind = StatusEffect.blind();
        target.afflict(blind);
        return new SkillResult(this, user, List.of(Hit.effect(target, blind)));
    }
}
