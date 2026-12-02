package com.cheemsquest.domain;

import com.cheemsquest.engine.dungeon.DungeonLayout;
import com.cheemsquest.engine.dungeon.Room;
import com.cheemsquest.engine.dungeon.RoomType;
import com.cheemsquest.engine.dungeon.RunStatus;
import com.cheemsquest.persistence.DungeonRun;

import java.util.List;
import java.util.Set;
import java.util.UUID;
import java.util.stream.Collectors;

public record DungeonRunView(UUID id, String dungeon, String name, long seed, RunStatus status, String currentRoom,
                             List<List<RoomView>> layers) {

    public enum RoomState {
        CURRENT,
        CLEARED,
        AVAILABLE,
        LOCKED
    }

    public record RoomView(String id, int layer, int column, RoomType type, RoomState state, List<Integer> next) {
    }

    static DungeonRunView from(DungeonRun run) {
        List<List<RoomView>> layers = run.isLayoutOutdated() ? List.of() : rooms(run, run.layout());
        return new DungeonRunView(run.getId(), run.getDungeon().getCode(), run.getDungeon().getName(), run.getSeed(),
                run.getStatus(), run.getCurrentRoom(), layers);
    }

    private static List<List<RoomView>> rooms(DungeonRun run, DungeonLayout layout) {
        String current = run.getCurrentRoom();
        Set<String> cleared = run.getClearedRooms();
        Set<String> choices = run.getStatus().isOver()
                ? Set.of()
                : layout.choices(current, cleared).stream().map(Room::id).collect(Collectors.toSet());
        return layout.layers().stream()
                .map(layer -> layer.stream()
                        .map(room -> new RoomView(room.id(), room.layer(), room.column(),
                                layout.isRevealed(room, current) ? room.type() : null,
                                stateOf(room.id(), current, cleared, choices), room.next()))
                        .toList())
                .toList();
    }

    private static RoomState stateOf(String room, String current, Set<String> cleared, Set<String> choices) {
        if (room.equals(current)) {
            return RoomState.CURRENT;
        }
        if (cleared.contains(room)) {
            return RoomState.CLEARED;
        }
        return choices.contains(room) ? RoomState.AVAILABLE : RoomState.LOCKED;
    }
}
