package com.cheemsquest.engine.skill;

import com.cheemsquest.engine.model.Combatant;
import com.cheemsquest.engine.model.StatusEffect;
import com.cheemsquest.engine.model.StatusType;

import java.util.List;
import java.util.Optional;
import java.util.random.RandomGenerator;

public class ManaNap implements Skill {

    static final int HEAL_PERCENT = 25;
    static final int MANA_PERCENT = 40;
    static final int DROWSY_TURNS = 1;

    @Override
    public String code() {
        return "MANA_NAP";
    }

    @Override
    public String name() {
        return "Mana Nap";
    }

    @Override
    public Targeting targeting() {
        return Targeting.SELF;
    }

    @Override
    public SkillResult use(Combatant user, List<Combatant> targets, RandomGenerator rng) {
        targeting().validate(targets);
        int power = (user.getStats().maxHp() * HEAL_PERCENT + 99) / 100;
        StatusEffect drowsy = StatusEffect.drowsy(DROWSY_TURNS);
        int healed = user.heal(power);
        user.getPool().ifPresent(pool -> user.restore((pool.max() * MANA_PERCENT + 99) / 100));
        user.afflict(drowsy);
        return new SkillResult(this, user, List.of(new Hit(user, healed, HitOutcome.HEAL).inflicting(drowsy)));
    }

    @Override
    public Optional<StatusType> blockedBy() {
        return Optional.of(StatusType.DROWSY);
    }
}
