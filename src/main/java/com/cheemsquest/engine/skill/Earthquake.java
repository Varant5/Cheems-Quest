package com.cheemsquest.engine.skill;

import com.cheemsquest.engine.attribute.DamageType;
import com.cheemsquest.engine.attribute.Element;
import com.cheemsquest.engine.model.Charge;
import com.cheemsquest.engine.model.Combatant;
import com.cheemsquest.engine.model.StatusEffect;
import com.cheemsquest.engine.model.StatusType;

import java.util.List;
import java.util.Optional;
import java.util.random.RandomGenerator;

public class Earthquake implements ChargedSkill {

    static final double MULTIPLIER = 1.3;

    @Override
    public String code() {
        return "EARTHQUAKE";
    }

    @Override
    public String name() {
        return "Earthquake";
    }

    @Override
    public Targeting targeting() {
        return Targeting.ALL_ENEMIES;
    }

    @Override
    public DamageType damageType() {
        return DamageType.MAGIC;
    }

    @Override
    public Optional<Element> element() {
        return Optional.of(Element.EARTH);
    }

    @Override
    public Optional<StatusType> inflicts() {
        return Optional.of(StatusType.STUN);
    }

    @Override
    public int cost() {
        return 45;
    }

    @Override
    public List<String> rankBonuses() {
        return List.of("60% stun each");
    }

    @Override
    public SkillResult windUp(Combatant user, int stage, RandomGenerator rng) {
        return new SkillResult(this, user, List.of());
    }

    @Override
    public SkillResult release(Combatant user, List<Combatant> targets, Charge charge, RandomGenerator rng) {
        boolean lucky = user.consumeLuck();
        double stunChance = Ranks.of(user.rankOf(code()), 0.40, 0.60);
        List<Hit> hits = targets.stream()
                .filter(Combatant::isAlive)
                .map(target -> {
                    Hit hit = DamageFormula.sweep(this, user, target, MULTIPLIER, lucky, rng);
                    if (!hit.outcome().dealsDamage() || !target.isAlive() || rng.nextDouble() >= stunChance) {
                        return hit;
                    }
                    StatusEffect stun = StatusEffect.stun(1);
                    target.afflict(stun);
                    return hit.inflicting(stun);
                })
                .toList();
        return new SkillResult(this, user, hits);
    }
}
