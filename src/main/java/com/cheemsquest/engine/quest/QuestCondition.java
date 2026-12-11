package com.cheemsquest.engine.quest;

import java.util.EnumSet;
import java.util.Set;

public enum QuestCondition {
    LOCKED(EnumSet.of(QuestStatus.LOCKED)),
    AVAILABLE(EnumSet.of(QuestStatus.AVAILABLE)),
    ACTIVE(EnumSet.of(QuestStatus.ACTIVE)),
    READY(EnumSet.of(QuestStatus.READY)),
    STARTED(EnumSet.of(QuestStatus.ACTIVE, QuestStatus.READY)),
    COMPLETED(EnumSet.of(QuestStatus.COMPLETED));

    private final Set<QuestStatus> statuses;

    QuestCondition(Set<QuestStatus> statuses) {
        this.statuses = statuses;
    }

    public boolean matches(QuestStatus status) {
        return statuses.contains(status);
    }
}
