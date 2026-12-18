package com.cheemsquest.engine.skill;

import com.cheemsquest.engine.attribute.Element;
import com.cheemsquest.engine.model.Combatant;

import java.util.ArrayList;
import java.util.List;
import java.util.random.RandomGenerator;

public class ChainLightning extends Spell {

    static final double MULTIPLIER = 1.0;

    public ChainLightning() {
        super("CHAIN_LIGHTNING", "Chain Lightning", Targeting.CHAIN, Element.LIGHTNING, MULTIPLIER, 30);
    }

    @Override
    public List<String> rankBonuses() {
        return List.of("jumps at 85% of the last hit");
    }

    @Override
    public SkillResult use(Combatant user, List<Combatant> targets, RandomGenerator rng) {
        targeting().validate(targets);
        boolean lucky = user.consumeLuck();
        List<Hit> hits = new ArrayList<>();
        double power = multiplier();
        double falloff = Ranks.of(user.rankOf(code()), 0.7, 0.85);
        for (Combatant target : targets) {
            if (!target.isAlive()) {
                continue;
            }
            hits.add(DamageFormula.strike(this, user, target, power, lucky && hits.isEmpty(), rng));
            power *= falloff;
        }
        return new SkillResult(this, user, hits);
    }
}
