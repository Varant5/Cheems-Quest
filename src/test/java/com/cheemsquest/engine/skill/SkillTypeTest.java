package com.cheemsquest.engine.skill;

import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.EnumSource;

import static org.assertj.core.api.Assertions.assertThat;

class SkillTypeTest {

    @ParameterizedTest
    @EnumSource(SkillType.class)
    void skillCodeMatchesItsType(SkillType type) {
        assertThat(type.skill().code()).isEqualTo(type.name());
    }
}
