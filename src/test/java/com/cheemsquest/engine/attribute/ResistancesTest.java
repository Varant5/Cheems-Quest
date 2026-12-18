package com.cheemsquest.engine.attribute;

import org.junit.jupiter.api.Test;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

class ResistancesTest {

    @Test
    void clampedKeepsValuesInRange() {
        assertThat(Resistances.clamped(120, -150, 10, 0)).isEqualTo(new Resistances(90, -100, 10, 0));
        assertThatThrownBy(() -> new Resistances(91, 0, 0, 0)).isInstanceOf(IllegalArgumentException.class);
    }

    @Test
    void addingResistancesCapsTheSum() {
        Resistances raincoat = new Resistances(0, 60, 0, 0);

        assertThat(raincoat.plus(raincoat)).isEqualTo(new Resistances(0, 90, 0, 0));
        assertThat(raincoat.of(Element.WATER)).isEqualTo(60);
    }
}
