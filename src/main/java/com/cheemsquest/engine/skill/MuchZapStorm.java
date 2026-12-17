package com.cheemsquest.engine.skill;

import com.cheemsquest.engine.attribute.DamageType;
import com.cheemsquest.engine.attribute.Element;
import com.cheemsquest.engine.model.Combatant;

import java.util.List;
import java.util.Optional;
import java.util.random.RandomGenerator;

public class MuchZapStorm implements Skill {

    static final double MULTIPLIER = 0.6;

    @Override
    public String code() {
        return "MUCH_ZAP_STORM";
    }

    @Override
    public String name() {
        return "Much Zap Storm";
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
        return Optional.of(Element.LIGHTNING);
    }

    @Override
    public int cost() {
        return 35;
    }

    @Override
    public SkillResult use(Combatant user, List<Combatant> targets, RandomGenerator rng) {
        targeting().validate(targets);

        boolean lucky = user.consumeLuck();
        List<Hit> hits = targets.stream()
                .filter(Combatant::isAlive)
                .map(target -> DamageFormula.sweep(this, user, target, MULTIPLIER, lucky, rng))
                .toList();
        return new SkillResult(this, user, hits);
    }
}
