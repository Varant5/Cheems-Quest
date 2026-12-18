package com.cheemsquest.engine.skill;

import com.cheemsquest.engine.model.Combatant;
import com.cheemsquest.engine.model.StatusEffect;
import com.cheemsquest.engine.model.StatusType;

import java.util.List;
import java.util.Optional;
import java.util.random.RandomGenerator;

public class ClawSwipe implements Skill {

    static final double MULTIPLIER = 1.0;
    static final int BLEED_TURNS = 2;
    static final int MIN_BLEED_DAMAGE = 2;

    @Override
    public String code() {
        return "CLAW_SWIPE";
    }

    @Override
    public String name() {
        return "Claw Swipe";
    }

    @Override
    public Targeting targeting() {
        return Targeting.SINGLE;
    }

    @Override
    public Optional<StatusType> inflicts() {
        return Optional.of(StatusType.BLEED);
    }

    @Override
    public double rankMultiplier(int rank) {
        return 1.0 + BASIC_RANK_DAMAGE_BONUS * (rank - 1);
    }

    @Override
    public List<String> rankBonuses() {
        return List.of("40% bleed chance", "50% bleed chance");
    }

    @Override
    public SkillResult use(Combatant user, List<Combatant> targets, RandomGenerator rng) {
        targeting().validate(targets);
        Combatant target = targets.getFirst();
        Hit hit = DamageFormula.strike(this, user, target, MULTIPLIER, user.consumeLuck(), rng);
        if (!hit.outcome().dealsDamage() || !target.isAlive() || target.has(StatusType.BLEED)
                || rng.nextDouble() >= Ranks.of(user.rankOf(code()), 0.30, 0.40, 0.50)) {
            return new SkillResult(this, user, List.of(hit));
        }
        target.afflict(StatusEffect.bleed(BLEED_TURNS,
                Math.max(MIN_BLEED_DAMAGE, user.getStats().attack(damageType()) / 8)));
        return new SkillResult(this, user, List.of(hit.inflicting(target.status(StatusType.BLEED).orElseThrow())));
    }
}
