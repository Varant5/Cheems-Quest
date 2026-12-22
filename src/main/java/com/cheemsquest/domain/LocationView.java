package com.cheemsquest.domain;

import com.cheemsquest.persistence.GameCharacter;
import com.cheemsquest.persistence.Location;

import java.util.List;
import java.util.Map;
import java.util.Set;

public record LocationView(String code, String name, String description, List<LocationExitView> exits,
                           List<SceneFeatureView> features, List<NpcView> npcs, boolean shop, String shopkeeper, boolean workbench,
                           Integer healPricePerHp, boolean safehouse) {

    static LocationView of(GameCharacter character, QuestCodes questCodes) {
        Location location = character.getLocation();
        Set<String> visited = character.visitedLocationCodes();
        Set<String> itemCodes = character.itemCodes();
        List<LocationExitView> exits = location.getExits().entrySet().stream()
                .sorted(Map.Entry.comparingByKey())
                .map(exit -> {
                    Location target = exit.getValue();
                    boolean discovered = visited.contains(target.getCode());
                    List<String> requirements = location.gate(exit.getKey())
                            .map(gate -> gate.unmetBy(character.getLevel(), questCodes.started(), questCodes.completed(),
                                    itemCodes))
                            .orElse(List.of());
                    return new LocationExitView(exit.getKey(), discovered ? target.getCode() : null,
                            discovered ? target.getName() : GameRules.UNKNOWN_LOCATION_NAME, discovered,
                            requirements,
                            location.hotspot(exit.getKey()).map(ScenePosition::from).orElse(null));
                })
                .toList();
        List<SceneFeatureView> features = location.getFeatures().entrySet().stream()
                .sorted(Map.Entry.comparingByKey())
                .map(feature -> new SceneFeatureView(feature.getKey(), ScenePosition.from(feature.getValue())))
                .toList();
        return new LocationView(location.getCode(), location.getName(), location.getDescription(), exits,
                features, location.getNpcs().stream()
                        .map(npc -> NpcView.of(npc, character.getLevel(), questCodes))
                        .toList(), location.hasShop(),
                location.hasShop() ? ShopView.KeeperView.of(location).name() : null, location.hasWorkbench(),
                location.healPricePerHp().orElse(null), location.isSafehouse());
    }
}
