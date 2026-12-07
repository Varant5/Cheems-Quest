package com.cheemsquest.engine.model;

import com.cheemsquest.engine.attribute.CombatStats;
import org.junit.jupiter.api.Test;

import static org.assertj.core.api.Assertions.assertThat;

class StatsTest {

    @Test
    void convertsToCombatStatsWithTheSameValuesForBothDamageTypes() {
        assertThat(new Stats(42, 15, 2).toCombatStats()).isEqualTo(new CombatStats(42, 15, 15, 2, 2, 0, 0));
    }
}
