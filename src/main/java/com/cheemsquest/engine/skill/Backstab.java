package com.cheemsquest.engine.skill;

import com.cheemsquest.engine.model.Combatant;
import com.cheemsquest.engine.model.StatusType;

import java.util.List;
import java.util.random.RandomGenerator;

public class Backstab implements Skill {

    static final double MULTIPLIER = 1.0;
    static final double PER_DEBUFF = 0.35;
    static final int MAX_COUNTED_DEBUFFS = 3;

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
    public SkillResult use(Combatant user, List<Combatant> targets, RandomGenerator rng) {
        targeting().validate(targets);
        Combatant target = targets.getFirst();
        int debuffs = Math.min(MAX_COUNTED_DEBUFFS, target.debuffs().size());
        boolean hidden = user.has(StatusType.HIDDEN);
        boolean lucky = user.consumeLuck() || hidden;
        user.cure(StatusType.HIDDEN);
        Hit hit = DamageFormula.strike(this, user, target, MULTIPLIER + PER_DEBUFF * debuffs, lucky, rng);
        return new SkillResult(this, user, List.of(hit));
    }
}
