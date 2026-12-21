package com.cheemsquest.engine.dialogue;

import com.cheemsquest.engine.quest.QuestStatus;

import java.util.Optional;

public enum QuestTopic {
    TOO_WEAK(null),
    OFFER(DialogueAction.START_QUEST),
    IN_PROGRESS(null),
    THANKS(DialogueAction.COMPLETE_QUEST);

    private final DialogueAction action;

    QuestTopic(DialogueAction action) {
        this.action = action;
    }

    public Optional<DialogueAction> action() {
        return Optional.ofNullable(action);
    }

    public static Optional<QuestTopic> of(QuestStatus status, boolean prerequisiteMet) {
        return switch (status) {
            case LOCKED -> prerequisiteMet ? Optional.of(TOO_WEAK) : Optional.empty();
            case AVAILABLE -> Optional.of(OFFER);
            case ACTIVE -> Optional.of(IN_PROGRESS);
            case READY -> Optional.of(THANKS);
            case COMPLETED -> Optional.empty();
        };
    }
}
