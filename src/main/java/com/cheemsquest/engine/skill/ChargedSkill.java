package com.cheemsquest.engine.skill;

import com.cheemsquest.engine.model.Charge;
import com.cheemsquest.engine.model.Combatant;

import java.util.List;
import java.util.random.RandomGenerator;

public interface ChargedSkill extends Skill {

    default int chargeTurns() {
        return 1;
    }

    SkillResult windUp(Combatant user, int stage, RandomGenerator rng);

    SkillResult release(Combatant user, List<Combatant> targets, Charge charge, RandomGenerator rng);

    default boolean readyToRelease(Combatant user) {
        return user.getCharge()
                .filter(charge -> charge.skill().equals(code()) && charge.stage() >= chargeTurns())
                .isPresent();
    }

    @Override
    default int costFor(Combatant user) {
        return user.isCharging(code()) ? 0 : cost(user.rankOf(code()));
    }

    @Override
    default SkillResult use(Combatant user, List<Combatant> targets, RandomGenerator rng) {
        targeting().validate(targets);
        if (readyToRelease(user)) {
            Charge charge = user.dropCharge().orElseThrow();
            return release(user, targets, charge, rng);
        }
        Charge charge = user.getCharge()
                .filter(held -> held.skill().equals(code()))
                .map(Charge::next)
                .orElseGet(() -> Charge.start(code()));
        user.holdCharge(charge);
        SkillResult windUp = windUp(user, charge.stage(), rng);
        return new SkillResult(windUp.skill(), windUp.skillName(), windUp.user(), windUp.hits(), windUp.gold(), true);
    }
}
