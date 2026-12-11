package com.cheemsquest.engine.quest;

import org.junit.jupiter.api.Test;

import java.util.Arrays;

import static org.assertj.core.api.Assertions.assertThat;

class QuestConditionTest {

    @Test
    void startedCoversActiveAndReadyButNotCompleted() {
        assertThat(Arrays.stream(QuestStatus.values()).filter(QuestCondition.STARTED::matches))
                .containsExactly(QuestStatus.ACTIVE, QuestStatus.READY);
    }

    @Test
    void everyOtherConditionMatchesItsOwnStatusOnly() {
        for (QuestCondition condition : QuestCondition.values()) {
            if (condition == QuestCondition.STARTED) {
                continue;
            }
            assertThat(Arrays.stream(QuestStatus.values()).filter(condition::matches))
                    .containsExactly(QuestStatus.valueOf(condition.name()));
        }
    }
}
