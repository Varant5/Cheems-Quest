package com.cheemsquest.engine.skill;

import com.cheemsquest.engine.attribute.DamageType;
import com.cheemsquest.engine.model.Combatant;

import java.util.List;
import java.util.random.RandomGenerator;

public class StaffHit implements Skill {

    static final double MULTIPLIER = 1.0;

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
    public double rankMultiplier(int rank) {
        return 1.0 + BASIC_RANK_DAMAGE_BONUS * (rank - 1);
    }

    @Override
    public List<String> rankBonuses() {
        return List.of("+5 mana on a hit");
    }

    @Override
    public SkillResult use(Combatant user, List<Combatant> targets, RandomGenerator rng) {
        targeting().validate(targets);
        Hit hit = DamageFormula.strike(this, user, targets.getFirst(), MULTIPLIER, user.consumeLuck(), rng);
        if (hit.outcome().dealsDamage() && user.getPool().isPresent()) {
            user.restore(Ranks.of(user.rankOf(code()), 3, 5));
        }
        return new SkillResult(this, user, List.of(hit));
    }
}
