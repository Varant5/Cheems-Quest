package com.cheemsquest.engine.skill;

import com.cheemsquest.engine.attribute.DamageType;
import com.cheemsquest.engine.attribute.Element;
import com.cheemsquest.engine.model.Combatant;

import java.util.List;
import java.util.Optional;
import java.util.random.RandomGenerator;

public class SuchFireball implements Skill {

    static final double MULTIPLIER = 1.5;
    static final double MISS_CHANCE = 0.25;

    @Override
    public String code() {
        return "SUCH_FIREBALL";
    }

    @Override
    public String name() {
        return "Such Fireball";
    }

    @Override
    public Targeting targeting() {
        return Targeting.SINGLE;
    }

    @Override
    public DamageType damageType() {
        return DamageType.MAGIC;
    }

    @Override
    public Optional<Element> element() {
        return Optional.of(Element.FIRE);
    }

    @Override
    public boolean finisher() {
        return true;
    }

    @Override
    public int cost() {
        return 20;
    }

    @Override
    public SkillResult use(Combatant user, List<Combatant> targets, RandomGenerator rng) {
        targeting().validate(targets);
        Combatant target = targets.getFirst();

        boolean lucky = user.consumeLuck();
        if (!lucky && rng.nextDouble() < MISS_CHANCE) {
            return new SkillResult(this, user, List.of(Hit.miss(target)));
        }
        Hit hit = DamageFormula.strike(this, user, target, MULTIPLIER, lucky, rng);
        return new SkillResult(this, user, List.of(hit));
    }
}
