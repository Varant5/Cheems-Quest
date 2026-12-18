package com.cheemsquest.engine.skill;

import com.cheemsquest.engine.FixedRandom;
import com.cheemsquest.engine.attribute.CombatStats;
import com.cheemsquest.engine.attribute.DamageType;
import com.cheemsquest.engine.model.Combatant;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;

import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;

class DamageFormulaTest {

    private static final double NEUTRAL_ROLL = 0.5;

    private static Combatant combatant(int physical, int magic, int physicalDefense, int magicDefense,
                                       int dodge, int crit) {
        return new Combatant("Doge", new CombatStats(100, physical, magic, physicalDefense, magicDefense, dodge, crit));
    }

    @ParameterizedTest
    @CsvSource({"PHYSICAL, 16", "MAGIC, 27"})
    void usesTheAttackAndDefenseOfTheDamageType(DamageType type, int expected) {
        Combatant mage = combatant(20, 30, 0, 0, 0, 0);
        Combatant target = combatant(0, 0, 4, 3, 0, 0);

        Hit hit = DamageFormula.strike(mage, target, 1.0, type, false, FixedRandom.of(NEUTRAL_ROLL));

        assertThat(hit.damage()).isEqualTo(expected);
        assertThat(hit.outcome()).isEqualTo(HitOutcome.HIT);
    }

    @Test
    void sweepScalesDefenseWithTheMultiplier() {
        Combatant warrior = combatant(25, 0, 0, 0, 0, 0);
        Combatant book = combatant(0, 0, 10, 0, 0, 0);

        Hit single = DamageFormula.strike(warrior, book, 0.6, DamageType.PHYSICAL, false, FixedRandom.of(NEUTRAL_ROLL));
        Hit sweep = DamageFormula.sweep(warrior, book, 0.6, DamageType.PHYSICAL, false, FixedRandom.of(NEUTRAL_ROLL));

        assertThat(single.damage()).isEqualTo(5);
        assertThat(sweep.damage()).isEqualTo(9);
    }

    @Test
    void dodgeRollBelowTheChanceMisses() {
        Combatant target = combatant(0, 0, 0, 0, 20, 0);

        Hit hit = DamageFormula.strike(combatant(20, 0, 0, 0, 0, 0), target, 1.0, DamageType.PHYSICAL, false,
                FixedRandom.of(0.19));

        assertThat(hit.outcome()).isEqualTo(HitOutcome.MISS);
        assertThat(target.getHp()).isEqualTo(100);
    }

    @Test
    void dodgeRollAtTheChanceHits() {
        Combatant target = combatant(0, 0, 0, 0, 20, 0);

        Hit hit = DamageFormula.strike(combatant(20, 0, 0, 0, 0, 0), target, 1.0, DamageType.PHYSICAL, false,
                FixedRandom.of(0.2, NEUTRAL_ROLL));

        assertThat(hit.outcome()).isEqualTo(HitOutcome.HIT);
        assertThat(hit.damage()).isEqualTo(20);
    }

    @Test
    void luckIgnoresDodgeAndCrits() {
        Combatant target = combatant(0, 0, 0, 0, 30, 0);

        Hit hit = DamageFormula.strike(combatant(20, 0, 0, 0, 0, 0), target, 1.0, DamageType.PHYSICAL, true,
                FixedRandom.of(NEUTRAL_ROLL));

        assertThat(hit.outcome()).isEqualTo(HitOutcome.CRITICAL);
        assertThat(hit.damage()).isEqualTo(30);
    }

    @Test
    void zeroChancesConsumeNoRolls() {
        Hit hit = DamageFormula.strike(combatant(20, 0, 0, 0, 0, 0), combatant(0, 0, 0, 0, 0, 0), 1.0,
                DamageType.PHYSICAL, false, FixedRandom.of(NEUTRAL_ROLL));

        assertThat(hit.outcome()).isEqualTo(HitOutcome.HIT);
    }

    @Test
    void critRollUsesTheAttackersCritPercent() {
        Hit hit = DamageFormula.strike(combatant(20, 0, 0, 0, 0, 25), combatant(0, 0, 0, 0, 0, 0), 1.0,
                DamageType.PHYSICAL, false, FixedRandom.of(0.24, NEUTRAL_ROLL));

        assertThat(hit.outcome()).isEqualTo(HitOutcome.CRITICAL);
        assertThat(hit.damage()).isEqualTo(30);
    }

    @Test
    void everyDamagingSkillCanCritNow() {
        Combatant sharp = combatant(20, 20, 0, 0, 0, 10);

        Hit bite = new Bite().use(sharp, List.of(combatant(0, 0, 0, 0, 0, 0)),
                FixedRandom.of(0.9, 0.05, NEUTRAL_ROLL)).hits().getFirst();

        assertThat(bite.outcome()).isEqualTo(HitOutcome.CRITICAL);
        assertThat(bite.damage()).isEqualTo(48);
    }

    @Test
    void dodgedStatusSkillsInflictNothing() {
        Combatant target = combatant(0, 0, 0, 0, 50, 0);

        Hit hit = new Headbutt().use(combatant(20, 0, 0, 0, 0, 0), List.of(target), FixedRandom.of(0.1))
                .hits().getFirst();

        assertThat(hit.outcome()).isEqualTo(HitOutcome.MISS);
        assertThat(hit.inflicted()).isNull();
        assertThat(target.getStatuses()).isEmpty();
    }

    @Test
    void breathAndDroolAreMagic() {
        assertThat(new FrostBreath().damageType()).isEqualTo(DamageType.MAGIC);
        assertThat(new ToxicDrool().damageType()).isEqualTo(DamageType.MAGIC);
        assertThat(new Bonk().damageType()).isEqualTo(DamageType.PHYSICAL);
    }

    @Test
    void gearDamageBonusBoostsOnlyItsDamageType() {
        Combatant geared = combatant(20, 20, 0, 0, 0, 0).withDamageBonus(DamageType.PHYSICAL, 50);
        Combatant target = combatant(0, 0, 0, 0, 0, 0);

        Hit physical = DamageFormula.strike(geared, target, 1.0, DamageType.PHYSICAL, false, FixedRandom.of(NEUTRAL_ROLL));
        Hit magic = DamageFormula.strike(geared, target, 1.0, DamageType.MAGIC, false, FixedRandom.of(NEUTRAL_ROLL));

        assertThat(physical.damage()).isEqualTo(30);
        assertThat(magic.damage()).isEqualTo(20);
        assertThat(geared.damageBonus(DamageType.MAGIC)).isZero();
    }

    @Test
    void plainSkillsNeedNoSpecialGear() {
        assertThat(new Bonk().requires()).isEmpty();
    }
}
