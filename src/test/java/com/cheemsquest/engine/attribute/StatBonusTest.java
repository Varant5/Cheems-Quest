package com.cheemsquest.engine.attribute;

import org.junit.jupiter.api.Test;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

class StatBonusTest {

    @Test
    void addsAttributesAndCombatBonusesTogether() {
        StatBonus helmet = new StatBonus(new Attributes(0, 0, 1, 2, 0), new CombatBonus(10, 0, 0, 3, 1, 0, 0));
        StatBonus stick = StatBonus.of(new CombatBonus(0, 2, 0, 0, 0, 0, 0));

        assertThat(helmet.plus(stick)).isEqualTo(
                new StatBonus(new Attributes(0, 0, 1, 2, 0), new CombatBonus(10, 2, 0, 3, 1, 0, 0)));
        assertThat(stick.plus(StatBonus.NONE)).isEqualTo(stick);
    }

    @Test
    void requiresBothParts() {
        assertThatThrownBy(() -> new StatBonus(null, CombatBonus.NONE)).isInstanceOf(IllegalArgumentException.class);
        assertThatThrownBy(() -> new StatBonus(Attributes.ZERO, null)).isInstanceOf(IllegalArgumentException.class);
    }
}
