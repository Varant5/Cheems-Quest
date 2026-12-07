package com.cheemsquest.engine.model;

import com.cheemsquest.engine.attribute.CombatStats;
import org.junit.jupiter.api.Test;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

class StatsTest {

    @Test
    void scalingBoostsHpAndAttackButNotDefense() {
        assertThat(new Stats(42, 15, 2).scaled(160)).isEqualTo(new Stats(67, 24, 2));
        assertThat(new Stats(42, 15, 2).scaled(100)).isEqualTo(new Stats(42, 15, 2));
    }

    @Test
    void convertsToCombatStatsWithTheSameValuesForBothDamageTypes() {
        assertThat(new Stats(42, 15, 2).toCombatStats()).isEqualTo(new CombatStats(42, 15, 15, 2, 2, 0, 0));
    }

    @Test
    void scaleRoundsToTheNearestWholeNumber() {
        assertThat(Stats.scale(35, 110)).isEqualTo(39);
        assertThat(Stats.scale(45, 110)).isEqualTo(50);
    }

    @Test
    void scaleNeedsAPositivePercent() {
        assertThatThrownBy(() -> Stats.scale(10, 0))
                .isInstanceOf(IllegalArgumentException.class)
                .hasMessageContaining("percent");
    }
}
