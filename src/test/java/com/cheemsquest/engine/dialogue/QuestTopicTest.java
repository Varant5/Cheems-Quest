package com.cheemsquest.engine.dialogue;

import com.cheemsquest.engine.quest.QuestStatus;
import org.junit.jupiter.api.Test;

import static org.assertj.core.api.Assertions.assertThat;

class QuestTopicTest {

    @Test
    void eachStepOfAQuestHasItsOwnTopic() {
        assertThat(QuestTopic.of(QuestStatus.AVAILABLE, true)).contains(QuestTopic.OFFER);
        assertThat(QuestTopic.of(QuestStatus.ACTIVE, true)).contains(QuestTopic.IN_PROGRESS);
        assertThat(QuestTopic.of(QuestStatus.READY, true)).contains(QuestTopic.THANKS);
        assertThat(QuestTopic.of(QuestStatus.COMPLETED, true)).isEmpty();
    }

    @Test
    void aLockedQuestIsOnlyMentionedOnceItsPrerequisiteIsDone() {
        assertThat(QuestTopic.of(QuestStatus.LOCKED, true)).contains(QuestTopic.TOO_WEAK);
        assertThat(QuestTopic.of(QuestStatus.LOCKED, false)).isEmpty();
    }

    @Test
    void offeringStartsAndThankingTurnsIn() {
        assertThat(QuestTopic.OFFER.action()).contains(DialogueAction.START_QUEST);
        assertThat(QuestTopic.THANKS.action()).contains(DialogueAction.COMPLETE_QUEST);
        assertThat(QuestTopic.TOO_WEAK.action()).isEmpty();
        assertThat(QuestTopic.IN_PROGRESS.action()).isEmpty();
    }
}
