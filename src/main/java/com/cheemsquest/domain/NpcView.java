package com.cheemsquest.domain;

import com.cheemsquest.engine.quest.QuestStatus;
import com.cheemsquest.persistence.Npc;

import java.util.List;

public record NpcView(String code, String name, ScenePosition position, QuestMarker questMarker) {

    public enum QuestMarker {
        OFFER,
        TURN_IN
    }

    static NpcView of(Npc npc, int level, QuestCodes questCodes) {
        List<QuestStatus> statuses = npc.getQuests().stream()
                .map(quest -> questCodes.statusOf(quest, level))
                .toList();
        QuestMarker marker = statuses.contains(QuestStatus.READY) ? QuestMarker.TURN_IN
                : statuses.contains(QuestStatus.AVAILABLE) ? QuestMarker.OFFER
                : null;
        return new NpcView(npc.getCode(), npc.getName(), ScenePosition.from(npc.getPosition()), marker);
    }
}
