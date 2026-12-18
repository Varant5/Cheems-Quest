package com.cheemsquest.engine.skill;

import com.cheemsquest.engine.item.GearRequirement;
import com.cheemsquest.engine.model.Combatant;
import com.cheemsquest.engine.model.StatusEffect;
import com.cheemsquest.engine.model.StatusType;

import java.util.List;
import java.util.Optional;
import java.util.random.RandomGenerator;

public class StunningRespect implements Skill {

    static final double MULTIPLIER = 0.5;
    static final double STUN_CHANCE = 0.60;

    @Override
    public String code() {
        return "STUNNING_RESPECT";
    }

    @Override
    public String name() {
        return "Stunning Respect";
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
    public Optional<GearRequirement> requires() {
        return Optional.of(GearRequirement.SHIELD);
    }

    @Override
    public int cost() {
        return 35;
    }

    @Override
    public SkillResult use(Combatant user, List<Combatant> targets, RandomGenerator rng) {
        targeting().validate(targets);
        Combatant target = targets.getFirst();

        Hit hit = DamageFormula.strike(this, user, target, MULTIPLIER, user.consumeLuck(), rng);
        if (!hit.outcome().dealsDamage() || !target.isAlive() || rng.nextDouble() >= STUN_CHANCE) {
            return new SkillResult(this, user, List.of(hit));
        }
        StatusEffect stun = StatusEffect.stun(1);
        target.afflict(stun);
        return new SkillResult(this, user, List.of(hit.inflicting(stun)));
    }
}
