package com.cheemsquest.engine.skill;

import com.cheemsquest.engine.ConstantRandom;
import com.cheemsquest.engine.FixedRandom;
import com.cheemsquest.engine.attribute.CombatStats;
import com.cheemsquest.engine.model.Combatant;
import com.cheemsquest.engine.model.StatusEffect;
import com.cheemsquest.engine.model.StatusType;
import org.junit.jupiter.api.Test;

import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

class StatusSkillTest {

    private final Combatant shibe = new Combatant("Soggy Shibe", CombatStats.basic(28, 12, 1));
    private final Combatant cheems = new Combatant("Cheems", CombatStats.basic(50, 10, 2));

    @Test
    void toxicDroolDealsLightDamageAndPoisons() {
        SkillResult result = new ToxicDrool().use(shibe, List.of(cheems), ConstantRandom.NEUTRAL);

        Hit hit = result.hits().getFirst();
        assertThat(hit.damage()).isEqualTo(5);
        assertThat(hit.inflicted()).isEqualTo(StatusEffect.poison(3, 3));
        assertThat(cheems.getStatuses()).containsExactly(StatusEffect.poison(3, 3));
    }

    @Test
    void toxicDroolDoesNotPoisonAKnockedOutTarget() {
        Combatant fainting = new Combatant("Cheems", CombatStats.basic(50, 10, 2), 3);

        Hit hit = new ToxicDrool().use(shibe, List.of(fainting), ConstantRandom.NEUTRAL).hits().getFirst();

        assertThat(hit.inflicted()).isNull();
        assertThat(fainting.getStatuses()).isEmpty();
    }

    @Test
    void luckyToxicDroolCrits() {
        shibe.bless();

        Hit hit = new ToxicDrool().use(shibe, List.of(cheems), ConstantRandom.NEUTRAL).hits().getFirst();

        assertThat(hit.outcome()).isEqualTo(HitOutcome.CRITICAL);
        assertThat(hit.damage()).isEqualTo(9);
    }

    @Test
    void headbuttStunsWhenTheRollIsLow() {
        Hit hit = new Headbutt().use(shibe, List.of(cheems), FixedRandom.of(0.5, 0.1)).hits().getFirst();

        assertThat(hit.damage()).isEqualTo(12);
        assertThat(hit.inflicted()).isEqualTo(StatusEffect.stun(1));
        assertThat(cheems.getStatuses()).containsExactly(StatusEffect.stun(1));
    }

    @Test
    void headbuttUsuallyJustHurts() {
        Hit hit = new Headbutt().use(shibe, List.of(cheems), FixedRandom.of(0.5, 0.9)).hits().getFirst();

        assertThat(hit.outcome()).isEqualTo(HitOutcome.HIT);
        assertThat(hit.inflicted()).isNull();
        assertThat(cheems.getStatuses()).isEmpty();
    }

    @Test
    void luckyHeadbuttCrits() {
        shibe.bless();

        Hit hit = new Headbutt().use(shibe, List.of(cheems), FixedRandom.of(0.5, 0.9)).hits().getFirst();

        assertThat(hit.outcome()).isEqualTo(HitOutcome.CRITICAL);
    }

    @Test
    void frostBreathHitsHardAndOftenFreezes() {
        Hit frozen = new FrostBreath().use(shibe, List.of(cheems), FixedRandom.of(0.5, 0.4)).hits().getFirst();

        assertThat(frozen.damage()).isEqualTo(14);
        assertThat(frozen.inflicted()).isEqualTo(StatusEffect.stun(1));

        Combatant other = new Combatant("Cheems", CombatStats.basic(50, 10, 2));
        shibe.bless();
        Hit crit = new FrostBreath().use(shibe, List.of(other), FixedRandom.of(0.5, 0.6)).hits().getFirst();
        assertThat(crit.outcome()).isEqualTo(HitOutcome.CRITICAL);
        assertThat(crit.inflicted()).isNull();
    }

    @Test
    void playerSkillsAreTheSkillTreeOnes() {
        assertThat(SkillType.values()).filteredOn(SkillType::isPlayerSkill)
                .containsExactly(SkillType.BONK, SkillType.BITE, SkillType.BONKING_SPIN,
                        SkillType.STUNNING_RESPECT, SkillType.STONKS, SkillType.BREAKTHROUGH, SkillType.RAGE,
                        SkillType.DEMOLISHING_STRIKE, SkillType.REFLECTING, SkillType.STAFF_HIT, SkillType.FIRE_BREATH,
                        SkillType.FLAME_CIRCLE, SkillType.WATER_SPLASH, SkillType.STORM, SkillType.EARTH_SPIKE,
                        SkillType.SAND_STORM, SkillType.EARTHQUAKE, SkillType.THUNDER_STRIKE, SkillType.CHAIN_LIGHTNING,
                        SkillType.LIGHTNING_SPEED, SkillType.MANA_NAP, SkillType.CLAW_SWIPE,
                        SkillType.DOUBLE_TAP, SkillType.FAST_ATTACK, SkillType.IN_THE_SHADOW, SkillType.BACKSTAB,
                        SkillType.TOXIC_FLASK, SkillType.SHANK, SkillType.STEAL, SkillType.PARALYZING_DART,
                        SkillType.FLASH_BANG, SkillType.SNEAKY_STAB, SkillType.FROM_THE_SHADOW);
    }

    @Test
    void stunningRespectHitsSoftlyAndUsuallyStuns() {
        Hit hit = new StunningRespect().use(cheems, List.of(shibe), FixedRandom.of(0.5, 0.59)).hits().getFirst();

        assertThat(hit.damage()).isEqualTo(4);
        assertThat(hit.outcome()).isEqualTo(HitOutcome.HIT);
        assertThat(hit.inflicted()).isEqualTo(StatusEffect.stun(1));
        assertThat(shibe.getStatuses()).containsExactly(StatusEffect.stun(1));
        assertThat(new StunningRespect().inflicts()).contains(StatusType.STUN);
    }

    @Test
    void stunningRespectSometimesOnlyHurts() {
        Hit hit = new StunningRespect().use(cheems, List.of(shibe), FixedRandom.of(0.5, 0.6)).hits().getFirst();

        assertThat(hit.inflicted()).isNull();
        assertThat(shibe.getStatuses()).isEmpty();
    }

    @Test
    void luckyStunningRespectCritsButDoesNotStunAKnockedOutTarget() {
        Combatant fainting = new Combatant("Soggy Shibe", CombatStats.basic(28, 12, 1), 3);
        cheems.bless();

        Hit hit = new StunningRespect().use(cheems, List.of(fainting), FixedRandom.of(0.5)).hits().getFirst();

        assertThat(hit.outcome()).isEqualTo(HitOutcome.CRITICAL);
        assertThat(hit.inflicted()).isNull();
        assertThat(fainting.isAlive()).isFalse();
    }

    @Test
    void stonksPaysOnlyForTheFinishingBlow() {
        SkillResult hurt = new Stonks().use(cheems, List.of(shibe), FixedRandom.of(0.5));

        assertThat(hurt.totalDamage()).isEqualTo(7);
        assertThat(hurt.gold()).isZero();

        Combatant fainting = new Combatant("Soggy Shibe", CombatStats.basic(28, 12, 1), 5);
        SkillResult finisher = new Stonks().use(cheems, List.of(fainting), FixedRandom.of(0.5));

        assertThat(finisher.totalDamage()).isEqualTo(5);
        assertThat(finisher.gold()).isEqualTo(10);
    }

    @Test
    void stonksCanCrit() {
        Combatant sharp = new Combatant("Cheems", new CombatStats(50, 10, 10, 2, 2, 0, 10));
        Hit rolled = new Stonks().use(sharp, List.of(shibe), FixedRandom.of(0.05, 0.5)).hits().getFirst();
        cheems.bless();
        Hit lucky = new Stonks().use(cheems, List.of(shibe), FixedRandom.of(0.5)).hits().getFirst();

        assertThat(rolled.outcome()).isEqualTo(HitOutcome.CRITICAL);
        assertThat(rolled.damage()).isEqualTo(11);
        assertThat(lucky.outcome()).isEqualTo(HitOutcome.CRITICAL);
    }

    @Test
    void skillResultRejectsNegativeGold() {
        assertThatThrownBy(() -> new SkillResult("STONKS", "Stonks", cheems, List.of(), -1))
                .isInstanceOf(IllegalArgumentException.class);
    }
}
