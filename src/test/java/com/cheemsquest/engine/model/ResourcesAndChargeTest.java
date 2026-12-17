package com.cheemsquest.engine.model;

import com.cheemsquest.engine.attribute.CombatStats;
import org.junit.jupiter.api.Test;

import java.util.random.RandomGenerator;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

class ResourcesAndChargeTest {

    private static final CombatStats STATS = CombatStats.basic(30, 10, 2);

    private static Combatant mage() {
        return new Combatant("Mage Doge", STATS).fueledBy(ResourcePool.mana(20, 5), 10);
    }

    @Test
    void rejectsInvalidPools() {
        assertThatThrownBy(() -> ResourcePool.mana(0, 0)).isInstanceOf(IllegalArgumentException.class);
        assertThatThrownBy(() -> ResourcePool.stamina(10, -1)).isInstanceOf(IllegalArgumentException.class);
        assertThatThrownBy(() -> ResourcePool.stamina(10, 11)).isInstanceOf(IllegalArgumentException.class);
    }

    @Test
    void rejectsInvalidCharges() {
        assertThatThrownBy(() -> new Charge("BONK", 0, 0)).isInstanceOf(IllegalArgumentException.class);
        assertThatThrownBy(() -> new Charge("BONK", 1, -1)).isInstanceOf(IllegalArgumentException.class);
    }

    @Test
    void spendingValidatesCostAndBudget() {
        Combatant mage = mage();

        assertThatThrownBy(() -> mage.spend(-1)).isInstanceOf(IllegalArgumentException.class);
        assertThatThrownBy(() -> mage.spend(11))
                .isInstanceOf(IllegalStateException.class)
                .hasMessageContaining("needs 11");
        mage.spend(4);
        assertThat(mage.getResource()).isEqualTo(6);
    }

    @Test
    void combatantWithoutPoolSpendsAndRestoresNothing() {
        Combatant plain = new Combatant("Cheems", STATS);

        plain.spend(50);

        assertThat(plain.restore(5)).isZero();
        assertThat(plain.regenerate()).isZero();
        assertThat(plain.getPool()).isEmpty();
    }

    @Test
    void restoringIsCappedAndRejectsNegatives() {
        Combatant mage = mage();

        assertThatThrownBy(() -> mage.restore(-1)).isInstanceOf(IllegalArgumentException.class);
        assertThat(mage.regenerate()).isEqualTo(5);
        assertThat(mage.restore(100)).isEqualTo(5);
        assertThat(mage.getResource()).isEqualTo(20);
    }

    @Test
    void chargeOnlyAbsorbsRealDamage() {
        Combatant cheems = new Combatant("Cheems", STATS);
        cheems.absorbIntoCharge(5);
        assertThat(cheems.getCharge()).isEmpty();
        assertThat(cheems.isCharging("BONK")).isFalse();

        cheems.holdCharge(Charge.start("BONK"));
        cheems.absorbIntoCharge(0);
        cheems.absorbIntoCharge(7);

        assertThat(cheems.isCharging("BONK")).isTrue();
        assertThat(cheems.isCharging("BITE")).isFalse();
        assertThat(cheems.dropCharge()).contains(new Charge("BONK", 1, 7));
        assertThat(cheems.dropCharge()).isEmpty();
    }

    @Test
    void cooldownsRejectEmptyDurationsAndIgnoreFinishedOnes() {
        Combatant cheems = new Combatant("Cheems", STATS);

        assertThatThrownBy(() -> cheems.startCooldown("BONK", 0)).isInstanceOf(IllegalArgumentException.class);
        cheems.restoreCooldown("BONK", 0);
        assertThat(cheems.isReady("BONK")).isTrue();
        cheems.restoreCooldown("BONK", 2);
        assertThat(cheems.getCooldowns()).containsEntry("BONK", 2);
    }

    @Test
    void consumingAMissingStatusDoesNothing() {
        Combatant cheems = new Combatant("Cheems", STATS);

        cheems.consumeOne(StatusType.HASTE);

        assertThat(cheems.getStatuses()).isEmpty();
    }

    @Test
    void burnHurtsEachTurn() {
        Combatant cheems = new Combatant("Cheems", STATS);
        cheems.afflict(StatusEffect.burn(2, 3));

        assertThat(cheems.startTurn()).containsExactly(new StatusTick(cheems, StatusType.BURN, 3));
        assertThat(cheems.getHp()).isEqualTo(27);
    }

    @Test
    void faintedCombatantTakesNoTicks() {
        Combatant fainted = new Combatant("Cheems", STATS, 0);
        fainted.afflict(StatusEffect.poison(2, 1));
        fainted.afflict(StatusEffect.bleed(2, 1));
        fainted.afflict(StatusEffect.burn(2, 1));
        fainted.afflict(StatusEffect.shocked(2, 100));

        assertThat(fainted.startTurn(() -> 0L)).isEmpty();
    }

    @Test
    void shockSkipsTheTurnOnlyWhenTheRollFails() {
        Combatant cheems = new Combatant("Cheems", STATS);
        cheems.afflict(StatusEffect.shocked(3, 50));
        RandomGenerator low = () -> 0L;
        RandomGenerator high = () -> -1L;

        assertThat(cheems.startTurn(low)).containsExactly(new StatusTick(cheems, StatusType.SHOCKED, 0));
        assertThat(cheems.startTurn(high)).isEmpty();
        assertThat(cheems.startTurn()).isEmpty();
    }

    @Test
    void stunTakesPriorityOverShock() {
        Combatant cheems = new Combatant("Cheems", STATS);
        cheems.afflict(StatusEffect.stun(1));
        cheems.afflict(StatusEffect.shocked(2, 100));

        assertThat(cheems.startTurn(() -> 0L)).containsExactly(new StatusTick(cheems, StatusType.STUN, 0));
    }
}
