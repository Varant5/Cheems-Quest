package com.cheemsquest.domain;

import com.cheemsquest.domain.WorldMapView.MapLocationView;
import com.cheemsquest.domain.WorldMapView.MapMarker;
import com.cheemsquest.engine.world.Direction;
import com.cheemsquest.engine.world.FogOfWar;
import com.cheemsquest.engine.world.GridPosition;
import com.cheemsquest.engine.world.Visibility;
import com.cheemsquest.engine.world.WorldLayout;
import com.cheemsquest.persistence.GameCharacter;
import com.cheemsquest.persistence.GameCharacterRepository;
import com.cheemsquest.persistence.Location;
import com.cheemsquest.persistence.LocationRepository;
import com.cheemsquest.persistence.QuestProgressRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.EnumMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.UUID;
import java.util.function.Function;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class WorldService {

    private final LocationRepository locations;
    private final GameCharacterRepository characters;
    private final QuestProgressRepository progresses;

    @Transactional(readOnly = true)
    public WorldMapView map(UUID characterId) {
        GameCharacter character = characters.findById(characterId)
                .orElseThrow(() -> new NotFoundException("Character " + characterId + " not found"));
        Map<String, Location> byCode = locations.findAll().stream()
                .collect(Collectors.toMap(Location::getCode, Function.identity()));
        Map<String, Map<Direction, String>> exits = byCode.values().stream()
                .collect(Collectors.toMap(Location::getCode, WorldService::exitCodes));
        Map<String, GridPosition> layout = WorldLayout.layout(GameRules.HOME_LOCATION, exits);
        Map<String, Visibility> revealed = FogOfWar.reveal(character.visitedLocationCodes(), exits);
        QuestCodes questCodes = QuestCodes.of(progresses.findByCharacterId(characterId));

        int minX = revealed.keySet().stream().mapToInt(code -> layout.get(code).x()).min().orElse(0);
        int minY = revealed.keySet().stream().mapToInt(code -> layout.get(code).y()).min().orElse(0);
        List<MapLocationView> shown = revealed.entrySet().stream()
                .map(entry -> {
                    Location location = byCode.get(entry.getKey());
                    GridPosition position = layout.get(entry.getKey());
                    int x = position.x() - minX;
                    int y = position.y() - minY;
                    int floor = position.floor();
                    return entry.getValue() == Visibility.DISCOVERED
                            ? new MapLocationView(location.getCode(), location.getName(), x, y, floor, true,
                                    location.isSafe(), location.isSafehouse(),
                                    markers(location, character.getLevel(), questCodes), exits.get(location.getCode()),
                                    gateRequirements(location))
                            : new MapLocationView(location.getCode(), GameRules.UNKNOWN_LOCATION_NAME, x, y, floor,
                                    false, false, false, List.of(), Map.of(), Map.of());
                })
                .sorted(Comparator.comparingInt(MapLocationView::floor)
                        .thenComparingInt(MapLocationView::y)
                        .thenComparingInt(MapLocationView::x))
                .toList();
        int width = shown.stream().mapToInt(MapLocationView::x).max().orElse(0) + 1;
        int height = shown.stream().mapToInt(MapLocationView::y).max().orElse(0) + 1;
        return new WorldMapView(width, height, shown);
    }

    private static List<MapMarker> markers(Location location, int level, QuestCodes questCodes) {
        List<NpcView.QuestMarker> quests = location.getNpcs().stream()
                .map(npc -> NpcView.of(npc, level, questCodes).questMarker())
                .filter(Objects::nonNull)
                .toList();
        List<MapMarker> markers = new ArrayList<>();
        if (quests.contains(NpcView.QuestMarker.TURN_IN)) {
            markers.add(MapMarker.QUEST_TURN_IN);
        }
        if (quests.contains(NpcView.QuestMarker.OFFER)) {
            markers.add(MapMarker.QUEST_OFFER);
        }
        if (location.hasShop()) {
            markers.add(MapMarker.SHOP);
        }
        if (location.healPricePerHp().isPresent()) {
            markers.add(MapMarker.HEALER);
        }
        if (location.hasWorkbench()) {
            markers.add(MapMarker.WORKBENCH);
        }
        return markers;
    }

    private static Map<Direction, List<String>> gateRequirements(Location location) {
        Map<Direction, List<String>> gates = new EnumMap<>(Direction.class);
        location.getGates().forEach((direction, gate) -> gates.put(direction, gate.requirements()));
        return gates;
    }

    private static Map<Direction, String> exitCodes(Location location) {
        Map<Direction, String> codes = new EnumMap<>(Direction.class);
        location.getExits().forEach((direction, target) -> codes.put(direction, target.getCode()));
        return codes;
    }
}
