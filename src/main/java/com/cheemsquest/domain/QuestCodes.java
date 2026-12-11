package com.cheemsquest.domain;

import com.cheemsquest.engine.quest.QuestStatus;
import com.cheemsquest.persistence.QuestProgress;

import java.util.List;
import java.util.Set;
import java.util.stream.Collectors;

record QuestCodes(Set<String> started, Set<String> completed) {

    static final QuestCodes NONE = new QuestCodes(Set.of(), Set.of());

    static QuestCodes of(List<QuestProgress> progresses) {
        Set<String> started = progresses.stream()
                .map(progress -> progress.getQuest().getCode())
                .collect(Collectors.toSet());
        Set<String> completed = progresses.stream()
                .filter(progress -> progress.getStatus() == QuestStatus.COMPLETED)
                .map(progress -> progress.getQuest().getCode())
                .collect(Collectors.toSet());
        return new QuestCodes(started, completed);
    }
}
