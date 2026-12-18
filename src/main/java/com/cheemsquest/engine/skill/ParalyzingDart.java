package com.cheemsquest.engine.skill;

import com.cheemsquest.engine.model.Combatant;
import com.cheemsquest.engine.model.StatusEffect;
import com.cheemsquest.engine.model.StatusType;

import java.util.List;
import java.util.Optional;
import java.util.random.RandomGenerator;

public class ParalyzingDart implements Skill {

    static final double MULTIPLIER = 0.4;

    @Override
    public String code() {
        return "PARALYZING_DART";
    }

    @Override
    public String name() {
        return "Paralyzing Dart";
    }

    @Override
    public Targeting targeting() {
        return Targeting.SINGLE;
    }

    @Override
    public Optional<StatusType> inflicts() {
        return Optional.of(StatusType.STUN);
    }

    @Override
    public int cost() {
        return 25;
    }

    @Override
    public List<String> rankBonuses() {
        return List.of("80% stun", "95% stun");
    }

    @Override
    public SkillResult use(Combatant user, List<Combatant> targets, RandomGenerator rng) {
        targeting().validate(targets);
        Combatant target = targets.getFirst();
        Hit hit = DamageFormula.strike(this, user, target, MULTIPLIER, user.consumeLuck(), rng);
        double stunChance = Ranks.of(user.rankOf(code()), 0.65, 0.80, 0.95);
        if (!hit.outcome().dealsDamage() || !target.isAlive() || rng.nextDouble() >= stunChance) {
            return new SkillResult(this, user, List.of(hit));
        }
        StatusEffect stun = StatusEffect.stun(1);
        target.afflict(stun);
        return new SkillResult(this, user, List.of(hit.inflicting(stun)));
    }
}
