package com.cheemsquest.engine.skill;

import com.cheemsquest.engine.model.Combatant;
import com.cheemsquest.engine.model.StatusType;

import java.util.List;
import java.util.random.RandomGenerator;

public class Backstab implements Skill {

    static final double MULTIPLIER = 1.0;

    @Override
    public String code() {
        return "BACKSTAB";
    }

    @Override
    public String name() {
        return "Backstab";
    }

    @Override
    public Targeting targeting() {
        return Targeting.SINGLE;
    }

    @Override
    public int cost() {
        return 25;
    }

    @Override
    public List<String> rankBonuses() {
        return List.of("+0.45x per debuff", "counts up to 4 debuffs");
    }

    @Override
    public SkillResult use(Combatant user, List<Combatant> targets, RandomGenerator rng) {
        targeting().validate(targets);
        Combatant target = targets.getFirst();
        int rank = user.rankOf(code());
        int debuffs = Math.min(Ranks.of(rank, 3, 3, 4), target.debuffs().size());
        boolean hidden = user.has(StatusType.HIDDEN);
        boolean lucky = user.consumeLuck() || hidden;
        user.cure(StatusType.HIDDEN);
        double multiplier = MULTIPLIER + Ranks.of(rank, 0.35, 0.45, 0.45) * debuffs;
        Hit hit = DamageFormula.strike(this, user, target, multiplier, lucky, rng);
        return new SkillResult(this, user, List.of(hit));
    }
}
