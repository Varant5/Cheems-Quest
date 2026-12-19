package com.cheemsquest.engine.skill;

import com.cheemsquest.engine.FixedRandom;
import com.cheemsquest.engine.attribute.CombatStats;
import com.cheemsquest.engine.attribute.DamageType;
import com.cheemsquest.engine.attribute.Element;
import com.cheemsquest.engine.attribute.Resistances;
import com.cheemsquest.engine.model.Combatant;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;

import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

class ElementalDamageTest {

    private static final double NEUTRAL_ROLL = 0.5;

    private static Combatant caster() {
        return new Combatant("Wizard", new CombatStats(100, 40, 40, 0, 0, 0, 0));
    }

    private static Combatant target(int defense, Resistances resistances) {
        return new Combatant("Doge", new CombatStats(500, 0, 0, defense, defense, 0, 0, resistances));
    }

    private static int hit(Combatant target, DamageFormula.Attack attack) {
        return DamageFormula.strike(caster(), target, 1.0, attack, false, 0, 1.0, FixedRandom.of(NEUTRAL_ROLL))
                .damage();
    }

    private static DamageFormula.Attack fire(int penetration) {
        return new DamageFormula.Attack(DamageType.MAGIC, Optional.of(Element.FIRE), penetration, 1.0);
    }

    @ParameterizedTest
    @CsvSource({"0, 40", "50, 20", "-25, 50", "90, 4"})
    void resistanceScalesElementalDamage(int fireResist, int expected) {
        Combatant doge = target(0, new Resistances(fireResist, 0, 0, 0));

        assertThat(hit(doge, fire(0))).isEqualTo(expected);
    }

    @Test
    void resistanceToAnotherElementDoesNothing() {
        Combatant doge = target(0, new Resistances(0, 90, 90, 90));

        assertThat(hit(doge, fire(0))).isEqualTo(40);
    }

    @Test
    void gearBonusBoostsOnlyItsOwnElement() {
        Combatant wizard = caster().withElementBonus(Element.FIRE, 25);
        Combatant doge = target(0, Resistances.NONE);
        DamageFormula.Attack water = new DamageFormula.Attack(DamageType.MAGIC, Optional.of(Element.WATER), 0, 1.0);

        int fireHit = DamageFormula.strike(wizard, doge, 1.0, fire(0), false, 0, 1.0, FixedRandom.of(NEUTRAL_ROLL))
                .damage();
        int waterHit = DamageFormula.strike(wizard, doge, 1.0, water, false, 0, 1.0, FixedRandom.of(NEUTRAL_ROLL))
                .damage();
        int plainHit = DamageFormula.strike(wizard, doge, 1.0, DamageFormula.Attack.plain(DamageType.MAGIC), false, 0,
                1.0, FixedRandom.of(NEUTRAL_ROLL)).damage();

        assertThat(fireHit).isEqualTo(50);
        assertThat(waterHit).isEqualTo(40);
        assertThat(plainHit).isEqualTo(40);
    }

    @Test
    void elementBonusCannotBeNegative() {
        assertThatThrownBy(() -> caster().withElementBonus(Element.WATER, -5))
                .isInstanceOf(IllegalArgumentException.class);
    }

    @Test
    void attacksWithoutAnElementIgnoreResistances() {
        Combatant doge = target(0, new Resistances(90, 90, 90, 90));

        assertThat(hit(doge, DamageFormula.Attack.plain(DamageType.MAGIC))).isEqualTo(40);
    }

    @Test
    void penetrationCutsDefense() {
        Combatant doge = target(20, Resistances.NONE);

        assertThat(hit(doge, DamageFormula.Attack.plain(DamageType.MAGIC))).isEqualTo(20);
        assertThat(hit(doge, new DamageFormula.Attack(DamageType.MAGIC, Optional.empty(), 30, 1.0))).isEqualTo(26);
    }

    @Test
    void penetrationCutsResistanceButNotWeakness() {
        assertThat(hit(target(0, new Resistances(50, 0, 0, 0)), fire(30))).isEqualTo(26);
        assertThat(hit(target(0, new Resistances(-25, 0, 0, 0)), fire(30))).isEqualTo(50);
    }

    @Test
    void elementalHitAlwaysDealsAtLeastOne() {
        Combatant doge = target(39, new Resistances(90, 0, 0, 0));

        assertThat(hit(doge, fire(0))).isEqualTo(1);
    }

    @Test
    void skillsCarryTheirElement() {
        assertThat(new SuchFireball().element()).contains(Element.FIRE);
        assertThat(new BrainFreeze().element()).contains(Element.WATER);
        assertThat(new MuchZapStorm().element()).contains(Element.LIGHTNING);
        assertThat(new BorkBolt().element()).isEmpty();
        assertThat(new Bonk().element()).isEmpty();
    }

    @Test
    void resistancesStayWithinBounds() {
        assertThatThrownBy(() -> new Resistances(91, 0, 0, 0)).isInstanceOf(IllegalArgumentException.class);
        assertThatThrownBy(() -> new Resistances(0, -101, 0, 0)).isInstanceOf(IllegalArgumentException.class);
        assertThat(new Resistances(80, -90, 0, 0).plus(new Resistances(30, -30, 0, 0)))
                .isEqualTo(new Resistances(90, -100, 0, 0));
    }

    @Test
    void scalingAnEnemyKeepsItsResistances() {
        Resistances resistances = new Resistances(-25, 50, 0, 0);
        CombatStats stats = new CombatStats(100, 10, 10, 0, 0, 0, 0, resistances);

        assertThat(stats.scaled(150).resistances()).isEqualTo(resistances);
    }
}
