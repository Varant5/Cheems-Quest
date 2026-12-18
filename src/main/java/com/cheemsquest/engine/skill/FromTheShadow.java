package com.cheemsquest.engine.skill;

import com.cheemsquest.engine.model.Combatant;
import com.cheemsquest.engine.model.StatusType;

import java.util.ArrayList;
import java.util.List;
import java.util.random.RandomGenerator;

public class FromTheShadow implements Skill {

    static final double MULTIPLIER = 1.0;
    static final double PER_DEBUFF = 0.4;
    static final int EXECUTE_PERCENT = 20;
    static final double LEAP_FACTOR = 0.5;

    @Override
    public String code() {
        return "FROM_THE_SHADOW";
    }

    @Override
    public String name() {
        return "From the Shadow";
    }

    @Override
    public Targeting targeting() {
        return Targeting.CHAIN;
    }

    @Override
    public int cost() {
        return 35;
    }

    @Override
    public SkillResult use(Combatant user, List<Combatant> targets, RandomGenerator rng) {
        targeting().validate(targets);
        Combatant target = targets.getFirst();
        List<StatusType> eaten = target.debuffs();
        eaten.forEach(target::cure);
        double multiplier = MULTIPLIER + PER_DEBUFF * eaten.size();
        Hit hit = DamageFormula.strike(this, user, target, multiplier, user.consumeLuck(), rng);
        if (hit.outcome().dealsDamage() && executable(target)) {
            hit = new Hit(target, hit.damage() + target.takeDamage(target.getHp()), hit.outcome());
        }
        List<Hit> hits = new ArrayList<>(List.of(hit));
        if (!target.isAlive()) {
            targets.stream()
                    .skip(1)
                    .filter(Combatant::isAlive)
                    .findFirst()
                    .ifPresent(next -> hits.add(
                            DamageFormula.strike(this, user, next, multiplier * LEAP_FACTOR, false, rng)));
        }
        return new SkillResult(this, user, hits);
    }

    static boolean executable(Combatant target) {
        return target.isAlive() && !target.isBoss()
                && target.getHp() * 100 <= target.getStats().maxHp() * EXECUTE_PERCENT;
    }
}
