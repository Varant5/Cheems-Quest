package com.cheemsquest.engine.skill;

import com.cheemsquest.engine.attribute.DamageType;
import com.cheemsquest.engine.model.Combatant;

import java.util.List;
import java.util.random.RandomGenerator;

public class StaffHit implements Skill {

    static final double MULTIPLIER = 1.0;
    static final int MANA_BACK = 3;

    @Override
    public String code() {
        return "STAFF_HIT";
    }

    @Override
    public String name() {
        return "Staff Hit";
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
    public SkillResult use(Combatant user, List<Combatant> targets, RandomGenerator rng) {
        targeting().validate(targets);
        Hit hit = DamageFormula.strike(this, user, targets.getFirst(), MULTIPLIER, user.consumeLuck(), rng);
        if (hit.outcome().dealsDamage() && user.getPool().isPresent()) {
            user.restore(MANA_BACK);
        }
        return new SkillResult(this, user, List.of(hit));
    }
}
