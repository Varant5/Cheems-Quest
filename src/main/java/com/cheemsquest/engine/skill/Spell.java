package com.cheemsquest.engine.skill;

import com.cheemsquest.engine.attribute.DamageType;
import com.cheemsquest.engine.attribute.Element;
import com.cheemsquest.engine.model.Combatant;
import com.cheemsquest.engine.model.StatusEffect;

import java.util.List;
import java.util.Optional;
import java.util.function.Function;
import java.util.random.RandomGenerator;

abstract class Spell implements Skill {

    private final String code;
    private final String name;
    private final Targeting targeting;
    private final Element element;
    private final double multiplier;
    private final int cost;

    Spell(String code, String name, Targeting targeting, Element element, double multiplier, int cost) {
        this.code = code;
        this.name = name;
        this.targeting = targeting;
        this.element = element;
        this.multiplier = multiplier;
        this.cost = cost;
    }

    @Override
    public String code() {
        return code;
    }

    @Override
    public String name() {
        return name;
    }

    @Override
    public Targeting targeting() {
        return targeting;
    }

    @Override
    public DamageType damageType() {
        return DamageType.MAGIC;
    }

    @Override
    public Optional<Element> element() {
        return Optional.of(element);
    }

    @Override
    public int cost() {
        return cost;
    }

    double multiplier() {
        return multiplier;
    }

    Optional<StatusEffect> aftermath(Combatant user, RandomGenerator rng) {
        return Optional.empty();
    }

    @Override
    public SkillResult use(Combatant user, List<Combatant> targets, RandomGenerator rng) {
        targeting().validate(targets);
        boolean lucky = user.consumeLuck();
        Function<Combatant, Hit> cast = targeting() == Targeting.ALL_ENEMIES
                ? target -> DamageFormula.sweep(this, user, target, multiplier, lucky, rng)
                : target -> DamageFormula.strike(this, user, target, multiplier, lucky, rng);
        List<Hit> hits = targets.stream()
                .filter(Combatant::isAlive)
                .map(target -> afflict(cast.apply(target), user, rng))
                .toList();
        return new SkillResult(this, user, hits);
    }

    Hit afflict(Hit hit, Combatant user, RandomGenerator rng) {
        Combatant target = hit.target();
        if (!hit.outcome().dealsDamage() || !target.isAlive()) {
            return hit;
        }
        return aftermath(user, rng)
                .map(effect -> {
                    target.afflict(effect);
                    return hit.inflicting(effect);
                })
                .orElse(hit);
    }
}
