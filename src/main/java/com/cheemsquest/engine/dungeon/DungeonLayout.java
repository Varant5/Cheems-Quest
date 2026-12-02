package com.cheemsquest.engine.dungeon;

import java.util.List;
import java.util.Optional;
import java.util.Set;

public record DungeonLayout(long seed, List<List<Room>> layers) {

    public DungeonLayout {
        layers = layers.stream().map(List::copyOf).toList();
    }

    public List<Room> entrances() {
        return layers.getFirst();
    }

    public Room boss() {
        return layers.getLast().getFirst();
    }

    public Optional<Room> room(String id) {
        return layers.stream()
                .flatMap(List::stream)
                .filter(room -> room.id().equals(id))
                .findFirst();
    }

    public List<Room> nextRooms(Room room) {
        if (room.layer() + 1 >= layers.size()) {
            return List.of();
        }
        List<Room> nextLayer = layers.get(room.layer() + 1);
        return room.next().stream().map(nextLayer::get).toList();
    }

    public List<Room> choices(String currentRoom, Set<String> cleared) {
        if (currentRoom == null) {
            return entrances();
        }
        if (!cleared.contains(currentRoom)) {
            return List.of();
        }
        return nextRooms(require(currentRoom));
    }

    public boolean isRevealed(Room room, String currentRoom) {
        int currentLayer = currentRoom == null ? -1 : require(currentRoom).layer();
        return room.layer() <= currentLayer + 1 || room.layer() == layers.size() - 1;
    }

    private Room require(String id) {
        return room(id).orElseThrow(() -> new IllegalArgumentException("no room " + id + " in this dungeon"));
    }
}
