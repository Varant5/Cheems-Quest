package com.cheemsquest.domain;

import com.cheemsquest.engine.quest.QuestStatus;
import com.cheemsquest.persistence.Quest;
import com.cheemsquest.persistence.QuestProgress;

import java.util.List;
import java.util.Set;
import java.util.stream.Collectors;

record QuestCodes(Set<String> started, Set<String> ready, Set<String> completed) {

    static final QuestCodes NONE = new QuestCodes(Set.of(), Set.of(), Set.of());

    static QuestCodes of(List<QuestProgress> progresses) {
        return new QuestCodes(codes(progresses, Set.of(QuestStatus.values())),
                codes(progresses, Set.of(QuestStatus.READY)),
                codes(progresses, Set.of(QuestStatus.COMPLETED)));
    }

    QuestStatus statusOf(Quest quest, int level) {
        String code = quest.getCode();
        if (completed.contains(code)) {
            return QuestStatus.COMPLETED;
        }
        if (ready.contains(code)) {
            return QuestStatus.READY;
        }
        if (started.contains(code)) {
            return QuestStatus.ACTIVE;
        }
        boolean strongEnough = quest.requiredLevel().map(required -> level >= required).orElse(true);
        return unlocks(quest) && strongEnough ? QuestStatus.AVAILABLE : QuestStatus.LOCKED;
    }

    boolean unlocks(Quest quest) {
        return quest.prerequisite().map(required -> completed.contains(required.getCode())).orElse(true);
    }

    private static Set<String> codes(List<QuestProgress> progresses, Set<QuestStatus> statuses) {
        return progresses.stream()
                .filter(progress -> statuses.contains(progress.getStatus()))
                .map(progress -> progress.getQuest().getCode())
                .collect(Collectors.toSet());
    }
}
