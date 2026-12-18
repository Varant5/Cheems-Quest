package com.cheemsquest.engine.skill;

import com.cheemsquest.engine.model.Combatant;
import com.cheemsquest.engine.model.StatusEffect;
import com.cheemsquest.engine.model.StatusType;

import java.util.List;
import java.util.Optional;
import java.util.random.RandomGenerator;

public class Shank implements Skill {

    static final double MULTIPLIER = 0.7;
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
    public List<String> rankBonuses() {
        return List.of("bleeds for 4 turns", "each stack bleeds 50% more");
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
        int perStack = Math.max(MIN_BLEED_DAMAGE, user.getStats().attack(damageType()) / 5)
                * Ranks.of(rank, 2, 2, 3) / 2;
        target.afflict(StatusEffect.bleed(Ranks.of(rank, 3, 4, 4), perStack));
        StatusEffect bleeding = target.getStatuses().stream()
                .filter(effect -> effect.type() == StatusType.BLEED)
                .findFirst()
                .orElseThrow();
        return new SkillResult(this, user, List.of(hit.inflicting(bleeding)));
    }
}
