package com.cheemsquest.engine.skill;

import com.cheemsquest.engine.item.GearRequirement;
import com.cheemsquest.engine.model.Charge;
import com.cheemsquest.engine.model.Combatant;
import com.cheemsquest.engine.model.StatusEffect;

import java.util.List;
import java.util.Optional;
import java.util.random.RandomGenerator;

public class Reflecting implements ChargedSkill {

    static final double MULTIPLIER = 0.5;
    static final int GUARD_PERCENT = 50;
    static final int RETURN_PERCENT = 150;

    @Override
    public String code() {
        return "REFLECTING";
    }

    @Override
    public String name() {
        return "Reflecting";
    }

    @Override
    public Targeting targeting() {
        return Targeting.SINGLE;
    }

    @Override
    public Optional<GearRequirement> requires() {
        return Optional.of(GearRequirement.SHIELD);
    }

    @Override
    public int cost() {
        return 25;
    }

    @Override
    public SkillResult windUp(Combatant user, int stage, RandomGenerator rng) {
        StatusEffect guard = StatusEffect.protectedBy(1, GUARD_PERCENT);
        user.afflict(guard);
        return new SkillResult(this, user, List.of(Hit.effect(user, guard)));
    }

    @Override
    public SkillResult release(Combatant user, List<Combatant> targets, Charge charge, RandomGenerator rng) {
        Combatant target = targets.getFirst();
        Hit hit = DamageFormula.strike(this, user, target, MULTIPLIER, user.consumeLuck(), rng);
        int payback = target.isAlive() ? target.takeDamage(charge.stored() * RETURN_PERCENT / 100) : 0;
        if (payback == 0) {
            return new SkillResult(this, user, List.of(hit));
        }
        HitOutcome outcome = hit.outcome().dealsDamage() ? hit.outcome() : HitOutcome.HIT;
        return new SkillResult(this, user, List.of(new Hit(target, hit.damage() + payback, outcome)));
    }
}
