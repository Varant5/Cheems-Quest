package com.cheemsquest.domain;

import com.cheemsquest.engine.quest.ObjectiveType;
import com.cheemsquest.engine.quest.QuestStatus;
import com.cheemsquest.persistence.Item;
import com.cheemsquest.persistence.Npc;
import com.cheemsquest.persistence.Quest;
import com.cheemsquest.persistence.QuestProgress;

public record QuestView(
        String code,
        String name,
        String description,
        ObjectiveType objectiveType,
        String target,
        int requiredAmount,
        int progress,
        QuestStatus status,
        int rewardExp,
        int rewardGold,
        String rewardItem,
        String requires,
        Integer requiredLevel,
        String giver,
        String giverLocation) {

    static QuestView of(Quest quest, QuestStatus status) {
        return of(quest, 0, status);
    }

    static QuestView from(QuestProgress progress) {
        return of(progress.getQuest(), progress.getProgress(), progress.getStatus());
    }

    private static QuestView of(Quest quest, int progress, QuestStatus status) {
        return new QuestView(quest.getCode(), quest.getName(), quest.getDescription(),
                quest.getObjectiveType(), quest.targetName(), quest.getRequiredAmount(), progress, status,
                quest.getRewardExp(), quest.getRewardGold(), quest.rewardItem().map(Item::getName).orElse(null),
                quest.prerequisite().map(Quest::getName).orElse(null), quest.requiredLevel().orElse(null),
                quest.giver().map(Npc::getName).orElse(null),
                quest.giver().map(giver -> giver.getLocation().getName()).orElse(null));
    }
}
