package com.cheemsquest.engine.skill;

import com.cheemsquest.engine.item.GearRequirement;
import com.cheemsquest.engine.model.Charge;
import com.cheemsquest.engine.model.Combatant;
import com.cheemsquest.engine.model.StatusEffect;

import java.util.List;
import java.util.Optional;
import java.util.random.RandomGenerator;

public class DemolishingStrike implements ChargedSkill {

    static final double MULTIPLIER = 2.6;
    static final double STUN_CHANCE = 0.50;

    @Override
    public String code() {
        return "DEMOLISHING_STRIKE";
    }

    @Override
    public String name() {
        return "Demolishing Strike";
    }

    @Override
    public Targeting targeting() {
        return Targeting.SINGLE;
    }

    @Override
    public Optional<GearRequirement> requires() {
        return Optional.of(GearRequirement.TWO_HANDED_WEAPON);
    }

    @Override
    public int penetrationPercent() {
        return 30;
    }

    @Override
    public int penetrationPercent(int rank) {
        return Ranks.of(rank, 30, 45, 45);
    }

    @Override
    public List<String> rankBonuses() {
        return List.of("ignores 45% armor", "50% stun on release");
    }

    @Override
    public int cost() {
        return 40;
    }

    @Override
    public SkillResult windUp(Combatant user, int stage, RandomGenerator rng) {
        return new SkillResult(this, user, List.of());
    }

    @Override
    public SkillResult release(Combatant user, List<Combatant> targets, Charge charge, RandomGenerator rng) {
        Combatant target = targets.getFirst();
        Hit hit = DamageFormula.strike(this, user, target, MULTIPLIER, user.consumeLuck(), rng);
        if (user.rankOf(code()) >= 3 && hit.outcome().dealsDamage() && target.isAlive()
                && rng.nextDouble() < STUN_CHANCE) {
            StatusEffect stun = StatusEffect.stun(1);
            target.afflict(stun);
            hit = hit.inflicting(stun);
        }
        return new SkillResult(this, user, List.of(hit));
    }
}
