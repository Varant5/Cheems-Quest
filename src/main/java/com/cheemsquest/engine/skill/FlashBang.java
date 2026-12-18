package com.cheemsquest.engine.skill;

import com.cheemsquest.engine.model.Combatant;
import com.cheemsquest.engine.model.StatusEffect;
import com.cheemsquest.engine.model.StatusType;

import java.util.List;
import java.util.Optional;
import java.util.random.RandomGenerator;

public class FlashBang implements Skill {

    @Override
    public String code() {
        return "FLASH_BANG";
    }

    @Override
    public String name() {
        return "Flash Bang";
    }

    @Override
    public Targeting targeting() {
        return Targeting.ALL_ENEMIES;
    }

    @Override
    public Optional<StatusType> inflicts() {
        return Optional.of(StatusType.BLIND);
    }

    @Override
    public int cost() {
        return 30;
    }

    @Override
    public int cost(int rank) {
        return Ranks.of(rank, 30, 25, 25);
    }

    @Override
    public List<String> rankBonuses() {
        return List.of("costs 25", "0.5x damage");
    }

    @Override
    public SkillResult use(Combatant user, List<Combatant> targets, RandomGenerator rng) {
        targeting().validate(targets);
        boolean lucky = user.consumeLuck();
        double multiplier = Ranks.of(user.rankOf(code()), 0.3, 0.3, 0.5);
        List<Hit> hits = targets.stream()
                .filter(Combatant::isAlive)
                .map(target -> {
                    Hit hit = DamageFormula.sweep(this, user, target, multiplier, lucky, rng);
                    if (!hit.outcome().dealsDamage() || !target.isAlive()) {
                        return hit;
                    }
                    StatusEffect blind = StatusEffect.blind();
                    target.afflict(blind);
                    return hit.inflicting(blind);
                })
                .toList();
        return new SkillResult(this, user, hits);
    }
}
