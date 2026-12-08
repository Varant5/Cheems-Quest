package com.cheemsquest.engine.attribute;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

class CombatStatsTest {

    private static final CombatStats SNOW_DOGE = new CombatStats(42, 15, 10, 2, 3, 5, 10);

    @Test
    void scalingBoostsHpFullyAndAttacksByHalf() {
        assertThat(SNOW_DOGE.scaled(160)).isEqualTo(new CombatStats(67, 20, 13, 2, 3, 5, 10));
        assertThat(SNOW_DOGE.scaled(100)).isEqualTo(SNOW_DOGE);
    }

    @ParameterizedTest
    @CsvSource({"35, 110, 39", "45, 110, 50", "10, 100, 10"})
    void scaleRoundsToTheNearestWholeNumber(int value, int percent, int expected) {
        assertThat(CombatStats.scale(value, percent)).isEqualTo(expected);
    }

    @Test
    void scaleNeedsAPositivePercent() {
        assertThatThrownBy(() -> CombatStats.scale(10, 0))
                .isInstanceOf(IllegalArgumentException.class)
                .hasMessageContaining("percent");
    }

    @ParameterizedTest
    @CsvSource({"PHYSICAL, 15, 2", "MAGIC, 10, 3"})
    void picksAttackAndDefenseByDamageType(DamageType type, int attack, int defense) {
        assertThat(SNOW_DOGE.attack(type)).isEqualTo(attack);
        assertThat(SNOW_DOGE.defense(type)).isEqualTo(defense);
    }
}
