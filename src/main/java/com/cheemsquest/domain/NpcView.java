package com.cheemsquest.domain;

import com.cheemsquest.persistence.Npc;

public record NpcView(String code, String name, ScenePosition position) {

    static NpcView of(Npc npc) {
        return new NpcView(npc.getCode(), npc.getName(), ScenePosition.from(npc.getPosition()));
    }
}
