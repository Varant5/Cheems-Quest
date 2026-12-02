package com.cheemsquest.domain;

import com.cheemsquest.engine.dungeon.RoomType;

import java.util.List;

public record DungeonRoomView(String room, RoomType type, List<String> log, int hp, int maxHp,
                              EncounterView encounter, DungeonRunView run) {
}
