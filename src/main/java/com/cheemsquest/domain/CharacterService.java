package com.cheemsquest.domain;

import com.cheemsquest.engine.hero.CharacterClass;
import com.cheemsquest.engine.world.Direction;
import com.cheemsquest.persistence.GameCharacter;
import com.cheemsquest.persistence.GameCharacterRepository;
import com.cheemsquest.persistence.Item;
import com.cheemsquest.persistence.ItemRepository;
import com.cheemsquest.persistence.Location;
import com.cheemsquest.persistence.LocationRepository;
import com.cheemsquest.persistence.Player;
import com.cheemsquest.persistence.PlayerRepository;
import com.cheemsquest.persistence.QuestProgressRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.context.ApplicationEventPublisher;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

@Service
@RequiredArgsConstructor
public class CharacterService {

    private final PlayerRepository players;
    private final GameCharacterRepository characters;
    private final ItemRepository items;
    private final EncounterService encounterService;
    private final DungeonService dungeonService;
    private final ApplicationEventPublisher events;
    private final QuestProgressRepository quests;
    private final LocationRepository locations;

    @Transactional
    public CharacterView create(UUID playerId, String characterName, CharacterClass characterClass) {
        Player player = players.findById(playerId)
                .orElseThrow(() -> new NotFoundException("Player " + playerId + " not found"));
        Location home = encounterService.homeLocation();
        String starterCode = GameRules.STARTER_WEAPONS.get(characterClass);
        Item starterWeapon = items.findById(starterCode)
                .orElseThrow(() -> new IllegalStateException("Starter weapon " + starterCode + " is missing"));

        GameCharacter character = new GameCharacter(player, characterName, characterClass, home);
        character.equip(character.addItem(starterWeapon));
        return CharacterView.from(characters.save(character), QuestCodes.NONE);
    }

    @Transactional(readOnly = true)
    public List<CharacterView> list(UUID playerId) {
        return characters.findByPlayerIdOrderByCreatedAt(playerId).stream()
                .map(character -> CharacterView.from(character, questCodes(character.getId())))
                .toList();
    }

    @Transactional(readOnly = true)
    public CharacterView get(UUID characterId) {
        return CharacterView.from(load(characterId), questCodes(characterId));
    }

    @Transactional
    public MoveView move(UUID characterId, Direction direction) {
        GameCharacter character = load(characterId);
        encounterService.findActive(characterId).ifPresent(active -> {
            throw new GameRuleException("You can't run from " + EncounterView.from(active).enemyNames() + ". Fight!");
        });
        dungeonService.findActive(characterId).ifPresent(run -> {
            throw new GameRuleException(character.getName() + " is deep in " + run.getDungeon().getName()
                    + ". Pick a room or leave the dungeon first.");
        });

        Location current = character.getLocation();
        Location destination = current.exit(direction)
                .orElseThrow(() -> new GameRuleException(
                        "Much wall. You can't go " + direction + " from " + current.getName() + "."));
        current.gate(direction).ifPresent(gate -> {
            QuestCodes questCodes = questCodes(characterId);
            List<String> unmet = gate.unmetBy(character.getLevel(), questCodes.started(), questCodes.completed(),
                    character.itemCodes());
            if (!unmet.isEmpty()) {
                throw new GameRuleException("Such gate. To enter " + destination.getName() + " you need "
                        + String.join(", ", unmet) + ".");
            }
        });
        StringBuilder message = new StringBuilder("You enter " + destination.getName() + ".");
        GameLog log = arrive(character, destination, message);
        Optional<EncounterView> encounter = encounterService.rollEncounter(character, destination);
        encounter.ifPresent(e -> message.append(' ').append(e.introduction()));

        return new MoveView(message.toString(), LocationView.of(character, questCodes(characterId)),
                character.getCurrentHp(), character.stats().maxHp(), encounter.orElse(null), log.lines());
    }

    @Transactional
    public MoveView travel(UUID characterId, String destinationCode) {
        GameCharacter character = load(characterId);
        encounterService.findActive(characterId).ifPresent(active -> {
            throw new GameRuleException("You can't run from " + EncounterView.from(active).enemyNames() + ". Fight!");
        });
        dungeonService.findActive(characterId).ifPresent(run -> {
            throw new GameRuleException(character.getName() + " is deep in " + run.getDungeon().getName()
                    + ". Leave the dungeon first.");
        });

        Location current = character.getLocation();
        Location destination = locations.findById(destinationCode)
                .orElseThrow(() -> new NotFoundException("Location " + destinationCode + " not found"));
        if (!current.isSafehouse()) {
            throw new GameRuleException("Waypoints only link safehouses, and " + current.getName()
                    + " is not one. Much walk.");
        }
        if (!character.visitedLocationCodes().contains(destination.getCode())) {
            throw new GameRuleException(character.getName() + " has never found that place. Much explore first.");
        }
        if (!destination.isSafehouse()) {
            throw new GameRuleException(destination.getName() + " has no waypoint. Much walk.");
        }
        if (destination.getCode().equals(current.getCode())) {
            throw new GameRuleException(character.getName() + " is already in " + current.getName() + ". Such travel.");
        }

        StringBuilder message = new StringBuilder("You take the waypoint to " + destination.getName() + ". Much fast.");
        GameLog log = arrive(character, destination, message);
        return new MoveView(message.toString(), LocationView.of(character, questCodes(characterId)),
                character.getCurrentHp(), character.stats().maxHp(), null, log.lines());
    }

    private GameLog arrive(GameCharacter character, Location destination, StringBuilder message) {
        character.moveTo(destination);
        if (destination.isRestSpot() && character.getCurrentHp() < character.stats().maxHp()) {
            character.restoreHp();
            message.append(" Much nap. HP fully restored.");
        }
        GameLog log = new GameLog();
        events.publishEvent(new LocationEnteredEvent(character.getId(), destination.getCode(), log));
        return log;
    }

    private QuestCodes questCodes(UUID characterId) {
        return QuestCodes.of(quests.findByCharacterId(characterId));
    }

    private GameCharacter load(UUID characterId) {
        return characters.findById(characterId)
                .orElseThrow(() -> new NotFoundException("Character " + characterId + " not found"));
    }
}
