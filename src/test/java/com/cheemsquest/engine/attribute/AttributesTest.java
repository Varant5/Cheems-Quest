package com.cheemsquest.engine.attribute;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;
import org.junit.jupiter.params.provider.EnumSource;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

class AttributesTest {

    private static final Attributes BASE = new Attributes(5, 3, 1, 4, 2);

    @ParameterizedTest
    @CsvSource({"-1, 0, 0, 0, 0", "0, -1, 0, 0, 0", "0, 0, -1, 0, 0", "0, 0, 0, -1, 0", "0, 0, 0, 0, -1"})
    void rejectsNegativeValues(int strength, int agility, int intelligence, int vitality, int luck) {
        assertThatThrownBy(() -> new Attributes(strength, agility, intelligence, vitality, luck))
                .isInstanceOf(IllegalArgumentException.class);
    }

    @Test
    void getsEachAttributeByName() {
        assertThat(BASE.get(Attribute.STRENGTH)).isEqualTo(5);
        assertThat(BASE.get(Attribute.AGILITY)).isEqualTo(3);
        assertThat(BASE.get(Attribute.INTELLIGENCE)).isEqualTo(1);
        assertThat(BASE.get(Attribute.VITALITY)).isEqualTo(4);
        assertThat(BASE.get(Attribute.LUCK)).isEqualTo(2);
    }

    @ParameterizedTest
    @EnumSource(Attribute.class)
    void addsToSingleAttribute(Attribute attribute) {
        Attributes raised = BASE.plus(attribute, 2);

        for (Attribute other : Attribute.values()) {
            int expected = BASE.get(other) + (other == attribute ? 2 : 0);
            assertThat(raised.get(other)).isEqualTo(expected);
        }
    }

    @Test
    void addsAttributesTogether() {
        assertThat(BASE.plus(new Attributes(1, 1, 1, 1, 1))).isEqualTo(new Attributes(6, 4, 2, 5, 3));
        assertThat(BASE.plus(Attributes.ZERO)).isEqualTo(BASE);
    }

    @Test
    void sumsTotal() {
        assertThat(BASE.total()).isEqualTo(15);
        assertThat(Attributes.ZERO.total()).isZero();
    }
}
