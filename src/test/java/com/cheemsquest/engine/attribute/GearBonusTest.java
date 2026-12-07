package com.cheemsquest.engine.attribute;

import org.junit.jupiter.api.Test;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

class GearBonusTest {

    @Test
    void addsAttributesAndCombatBonusesTogether() {
        GearBonus helmet = new GearBonus(new Attributes(0, 0, 1, 2, 0), new CombatBonus(10, 0, 0, 3, 1, 0, 0));
        GearBonus stick = GearBonus.of(new CombatBonus(0, 2, 0, 0, 0, 0, 0));

        assertThat(helmet.plus(stick)).isEqualTo(
                new GearBonus(new Attributes(0, 0, 1, 2, 0), new CombatBonus(10, 2, 0, 3, 1, 0, 0)));
        assertThat(stick.plus(GearBonus.NONE)).isEqualTo(stick);
    }

    @Test
    void requiresBothParts() {
        assertThatThrownBy(() -> new GearBonus(null, CombatBonus.NONE)).isInstanceOf(IllegalArgumentException.class);
        assertThatThrownBy(() -> new GearBonus(Attributes.ZERO, null)).isInstanceOf(IllegalArgumentException.class);
    }
}
