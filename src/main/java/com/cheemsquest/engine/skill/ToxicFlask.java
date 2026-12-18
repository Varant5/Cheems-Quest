package com.cheemsquest.engine.skill;

import com.cheemsquest.engine.model.Combatant;
import com.cheemsquest.engine.model.StatusEffect;
import com.cheemsquest.engine.model.StatusType;

import java.util.List;
import java.util.Optional;
import java.util.random.RandomGenerator;

public class ToxicFlask implements Skill {

    static final double MULTIPLIER = 0.3;
    static final int MIN_POISON_DAMAGE = 2;

    @Override
    public String code() {
        return "TOXIC_FLASK";
    }

    @Override
    public String name() {
        return "Toxic Flask";
    }

    @Override
    public Targeting targeting() {
        return Targeting.ALL_ENEMIES;
    }

    @Override
    public Optional<StatusType> inflicts() {
        return Optional.of(StatusType.POISON);
    }

    @Override
    public int cost() {
        return 30;
    }

    @Override
    public List<String> rankBonuses() {
        return List.of("poison lasts 4 turns", "poison hurts 50% more");
    }

    @Override
    public SkillResult use(Combatant user, List<Combatant> targets, RandomGenerator rng) {
        targeting().validate(targets);
        boolean lucky = user.consumeLuck();
        int rank = user.rankOf(code());
        int turns = Ranks.of(rank, 3, 4, 4);
        int damagePerTurn = Math.max(MIN_POISON_DAMAGE, user.getStats().attack(damageType()) / 6)
                * Ranks.of(rank, 2, 2, 3) / 2;
        List<Hit> hits = targets.stream()
                .filter(Combatant::isAlive)
                .map(target -> {
                    Hit hit = DamageFormula.sweep(this, user, target, MULTIPLIER, lucky, rng);
                    if (!hit.outcome().dealsDamage() || !target.isAlive()) {
                        return hit;
                    }
                    StatusEffect poison = StatusEffect.poison(turns, damagePerTurn);
                    target.afflict(poison);
                    return hit.inflicting(poison);
                })
                .toList();
        return new SkillResult(this, user, hits);
    }
}
