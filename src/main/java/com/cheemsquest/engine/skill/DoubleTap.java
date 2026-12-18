package com.cheemsquest.engine.skill;

import com.cheemsquest.engine.item.GearRequirement;
import com.cheemsquest.engine.model.Combatant;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import java.util.random.RandomGenerator;

public class DoubleTap implements Skill {

    static final double MULTIPLIER = 0.75;

    @Override
    public String code() {
        return "DOUBLE_TAP";
    }

    @Override
    public String name() {
        return "Double Tap";
    }

    @Override
    public Targeting targeting() {
        return Targeting.SINGLE;
    }

    @Override
    public Optional<GearRequirement> requires() {
        return Optional.of(GearRequirement.OFF_HAND_BLADE);
    }

    @Override
    public int cost() {
        return 15;
    }

    @Override
    public int cost(int rank) {
        return Ranks.of(rank, 15, 10, 10);
    }

    @Override
    public List<String> rankBonuses() {
        return List.of("costs 10", "+10% crit on each stab");
    }

    @Override
    public SkillResult use(Combatant user, List<Combatant> targets, RandomGenerator rng) {
        targeting().validate(targets);
        Combatant target = targets.getFirst();
        boolean lucky = user.consumeLuck();
        List<Hit> hits = new ArrayList<>();
        int critBonus = Ranks.of(user.rankOf(code()), 0, 0, 10);
        hits.add(DamageFormula.strike(this, user, target, MULTIPLIER, lucky, critBonus, rng));
        if (target.isAlive()) {
            hits.add(DamageFormula.strike(this, user, target, MULTIPLIER, false, critBonus, rng));
        }
        return new SkillResult(this, user, hits);
    }
}
