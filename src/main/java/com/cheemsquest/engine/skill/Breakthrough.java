package com.cheemsquest.engine.skill;

import com.cheemsquest.engine.model.Combatant;
import com.cheemsquest.engine.model.StatusEffect;
import com.cheemsquest.engine.model.StatusType;

import java.util.List;
import java.util.Optional;
import java.util.random.RandomGenerator;

public class Breakthrough implements Skill {

    static final double MULTIPLIER = 0.85;

    @Override
    public String code() {
        return "BREAKTHROUGH";
    }

    @Override
    public String name() {
        return "Breakthrough";
    }

    @Override
    public Targeting targeting() {
        return Targeting.SINGLE;
    }

    @Override
    public int penetrationPercent() {
        return 100;
    }

    @Override
    public Optional<StatusType> inflicts() {
        return Optional.of(StatusType.ARMOR_SHRED);
    }

    @Override
    public int cost() {
        return 25;
    }

    @Override
    public List<String> rankBonuses() {
        return List.of("-30% armor", "shred lasts 3 turns");
    }

    @Override
    public SkillResult use(Combatant user, List<Combatant> targets, RandomGenerator rng) {
        targeting().validate(targets);
        Combatant target = targets.getFirst();
        Hit hit = DamageFormula.strike(this, user, target, MULTIPLIER, user.consumeLuck(), rng);
        if (!hit.outcome().dealsDamage() || !target.isAlive()) {
            return new SkillResult(this, user, List.of(hit));
        }
        int rank = user.rankOf(code());
        StatusEffect shred = StatusEffect.armorShred(Ranks.of(rank, 2, 2, 3), Ranks.of(rank, 20, 30, 30));
        target.afflict(shred);
        return new SkillResult(this, user, List.of(hit.inflicting(shred)));
    }
}
