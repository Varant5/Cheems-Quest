package com.cheemsquest.engine.skilltree;

import com.cheemsquest.engine.skill.SkillType;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.EnumSource;

import static org.assertj.core.api.Assertions.assertThat;

class TalentTest {

    @ParameterizedTest
    @EnumSource(SkillType.class)
    void everyPlayerSkillHasAnActiveTalent(SkillType skill) {
        if (skill.isPlayerSkill()) {
            assertThat(Talent.forSkill(skill)).hasValueSatisfying(talent -> {
                assertThat(talent.isActive()).isTrue();
                assertThat(talent.displayName()).isEqualTo(skill.skill().name());
            });
        } else {
            assertThat(Talent.forSkill(skill)).isEmpty();
        }
    }
}
