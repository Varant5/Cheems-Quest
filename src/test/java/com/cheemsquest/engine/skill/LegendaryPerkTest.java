package com.cheemsquest.engine.skill;

import com.cheemsquest.engine.FixedRandom;
import com.cheemsquest.engine.attribute.CombatStats;
import com.cheemsquest.engine.attribute.DamageType;
import com.cheemsquest.engine.attribute.Element;
import com.cheemsquest.engine.model.Combatant;
import com.cheemsquest.engine.model.Perk;
import com.cheemsquest.engine.model.StatusEffect;
import com.cheemsquest.engine.model.StatusType;
import org.junit.jupiter.api.Test;

import java.util.List;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

class LegendaryPerkTest {

    private static final double NEUTRAL_ROLL = 0.5;

    private static Combatant fighter() {
        return new Combatant("Cheems", new CombatStats(100, 40, 40, 0, 0, 0, 0));
    }

    private static Combatant doge() {
        return new Combatant("Doge", new CombatStats(500, 20, 20, 0, 0, 0, 0));
    }

    @Test
    void homeRunStunsWhenTheRollHits() {
        Combatant batter = fighter().withPerk(Perk.HOME_RUN, 20);
        Combatant karen = doge();

        Hit hit = new Bonk().use(batter, List.of(karen), FixedRandom.of(NEUTRAL_ROLL, 0.1)).hits().getFirst();

        assertThat(karen.has(StatusType.STUN)).isTrue();
        assertThat(hit.inflicted()).isEqualTo(StatusEffect.stun(1));
    }

    @Test
    void homeRunMissesTheStunOnABadRoll() {
        Combatant batter = fighter().withPerk(Perk.HOME_RUN, 20);
        Combatant karen = doge();

        new Bonk().use(batter, List.of(karen), FixedRandom.of(NEUTRAL_ROLL, 0.9));

        assertThat(karen.has(StatusType.STUN)).isFalse();
    }

    @Test
    void bonkWithoutThePerkRollsNothingExtra() {
        Combatant karen = doge();

        new Bonk().use(fighter(), List.of(karen), FixedRandom.of(NEUTRAL_ROLL));

        assertThat(karen.has(StatusType.STUN)).isFalse();
    }

    @Test
    void spellDiscountCutsOnlyElementalSpells() {
        Combatant wizard = fighter().withPerk(Perk.SPELL_DISCOUNT, 20);

        assertThat(new FireBreath().costFor(wizard)).isEqualTo(20);
        assertThat(new FireBreath().costFor(fighter())).isEqualTo(25);
        assertThat(new ManaNap().costFor(wizard)).isEqualTo(new ManaNap().cost());
    }

    @Test
    void frostAuraSlowsWhoeverClawsTheWearer() {
        Combatant crowned = fighter().withPerk(Perk.FROST_AURA, 20);
        Combatant clawing = doge();

        DamageFormula.strike(clawing, crowned, 1.0, DamageType.PHYSICAL, false, FixedRandom.of(NEUTRAL_ROLL, 0.1));

        assertThat(clawing.status(StatusType.SLOW)).contains(
                StatusEffect.slow(DamageFormula.FROST_AURA_TURNS, DamageFormula.FROST_AURA_SLOW));
    }

    @Test
    void frostAuraIgnoresSpells() {
        Combatant crowned = fighter().withPerk(Perk.FROST_AURA, 20);
        Combatant casting = doge();

        DamageFormula.strike(casting, crowned, 1.0, DamageType.MAGIC, false, FixedRandom.of(NEUTRAL_ROLL));

        assertThat(casting.has(StatusType.SLOW)).isFalse();
    }

    @Test
    void reactionBoostAddsToReactionHits() {
        DamageFormula.Attack lightning = new DamageFormula.Attack(DamageType.MAGIC, Optional.of(Element.LIGHTNING), 0,
                1.0);
        Combatant plainTarget = doge();
        plainTarget.afflict(StatusEffect.wet(2));
        Combatant boostedTarget = doge();
        boostedTarget.afflict(StatusEffect.wet(2));

        Hit plain = DamageFormula.strike(fighter(), plainTarget, 1.0, lightning, false, 0, 1.0,
                FixedRandom.of(NEUTRAL_ROLL));
        Hit boosted = DamageFormula.strike(fighter().withPerk(Perk.REACTION_BOOST, 30), boostedTarget, 1.0,
                lightning, false, 0, 1.0, FixedRandom.of(NEUTRAL_ROLL));

        assertThat(plain.reaction()).isEqualTo(Reaction.SHOCK);
        assertThat(plain.damage()).isEqualTo(40);
        assertThat(boosted.damage()).isEqualTo(52);
    }

    @Test
    void shockZapGrowsWithTheBoost() {
        Combatant soaked = doge();

        assertThat(Reaction.shockDamage(soaked, 30)).isEqualTo(Reaction.shockDamage(soaked) * 130 / 100);
    }

    @Test
    void perksCannotBeNegative() {
        assertThatThrownBy(() -> fighter().withPerk(Perk.HOME_RUN, -1))
                .isInstanceOf(IllegalArgumentException.class);
    }
}
