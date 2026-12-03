package com.cheemsquest.domain;

import com.cheemsquest.engine.dungeon.DungeonLayout;
import com.cheemsquest.engine.dungeon.Room;
import com.cheemsquest.engine.dungeon.RoomType;
import com.cheemsquest.engine.dungeon.RunStatus;
import com.cheemsquest.engine.item.Rarity;
import com.cheemsquest.persistence.DungeonRun;

import java.util.List;
import java.util.Set;
import java.util.UUID;
import java.util.stream.Collectors;

public record DungeonRunView(UUID id, String dungeon, String name, long seed, RunStatus status, String currentRoom,
                             BagView bag, List<List<RoomView>> layers) {

    public record BagView(int gold, List<BagItemView> items) {
    }

    public record BagItemView(String code, String name, Rarity rarity) {
    }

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
        BagView bag = new BagView(run.getBagGold(), run.getBag().stream()
                .map(item -> new BagItemView(item.getCode(), item.getName(), item.getRarity()))
                .toList());
        return new DungeonRunView(run.getId(), run.getDungeon().getCode(), run.getDungeon().getName(), run.getSeed(),
                run.getStatus(), run.getCurrentRoom(), bag, layers);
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
