package com.cheemsquest.engine.skill;

import com.cheemsquest.engine.model.Combatant;

import java.util.List;
import java.util.random.RandomGenerator;

public class ProteinShake implements Skill {

    static final int HEAL_PERCENT = 20;
    static final int THIRSTY_BELOW_PERCENT = 70;
    static final int COOLDOWN = 4;

    @Override
    public String code() {
        return "PROTEIN_SHAKE";
    }

    @Override
    public String name() {
        return "Protein Shake";
    }

    @Override
    public Targeting targeting() {
        return Targeting.SELF;
    }

    @Override
    public int cooldown() {
        return COOLDOWN;
    }

    @Override
    public boolean usefulFor(Combatant user) {
        return user.getHp() * 100 <= user.getStats().maxHp() * THIRSTY_BELOW_PERCENT;
    }

    @Override
    public SkillResult use(Combatant user, List<Combatant> targets, RandomGenerator rng) {
        targeting().validate(targets);
        int healed = user.heal((user.getStats().maxHp() * HEAL_PERCENT + 99) / 100);
        return new SkillResult(this, user, List.of(new Hit(user, healed, HitOutcome.HEAL)));
    }
}
