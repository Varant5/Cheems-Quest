package com.cheemsquest.domain;

import com.cheemsquest.engine.hero.CharacterClass;
import com.cheemsquest.engine.quest.QuestStatus;
import com.cheemsquest.engine.world.Direction;
import com.cheemsquest.persistence.GameCharacter;
import com.cheemsquest.persistence.GameCharacterRepository;
import com.cheemsquest.persistence.Item;
import com.cheemsquest.persistence.ItemRepository;
import com.cheemsquest.persistence.Location;
import com.cheemsquest.persistence.Player;
import com.cheemsquest.persistence.PlayerRepository;
import com.cheemsquest.persistence.QuestProgressRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.context.ApplicationEventPublisher;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Optional;
import java.util.Set;
import java.util.UUID;
import java.util.stream.Collectors;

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
        return CharacterView.from(characters.save(character), Set.of());
    }

    @Transactional(readOnly = true)
    public List<CharacterView> list(UUID playerId) {
        return characters.findByPlayerIdOrderByCreatedAt(playerId).stream()
                .map(character -> CharacterView.from(character, completedQuestCodes(character.getId())))
                .toList();
    }

    @Transactional(readOnly = true)
    public CharacterView get(UUID characterId) {
        return CharacterView.from(load(characterId), completedQuestCodes(characterId));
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
            List<String> unmet = gate.unmetBy(character.getLevel(), completedQuestCodes(characterId),
                    character.itemCodes());
            if (!unmet.isEmpty()) {
                throw new GameRuleException("Such gate. To enter " + destination.getName() + " you need "
                        + String.join(", ", unmet) + ".");
            }
        });
        character.moveTo(destination);

        StringBuilder message = new StringBuilder("You enter " + destination.getName() + ".");
        if (destination.isRestSpot() && character.getCurrentHp() < character.stats().maxHp()) {
            character.restoreHp();
            message.append(" Much nap. HP fully restored.");
        }
        GameLog log = new GameLog();
        events.publishEvent(new LocationEnteredEvent(characterId, destination.getCode(), log));
        Optional<EncounterView> encounter = encounterService.rollEncounter(character, destination);
        encounter.ifPresent(e -> message.append(' ').append(e.introduction()));

        return new MoveView(message.toString(), LocationView.of(character, completedQuestCodes(characterId)),
                character.getCurrentHp(), character.stats().maxHp(), encounter.orElse(null), log.lines());
    }

    private Set<String> completedQuestCodes(UUID characterId) {
        return quests.findByCharacterIdAndStatus(characterId, QuestStatus.COMPLETED).stream()
                .map(progress -> progress.getQuest().getCode())
                .collect(Collectors.toSet());
    }

    private GameCharacter load(UUID characterId) {
        return characters.findById(characterId)
                .orElseThrow(() -> new NotFoundException("Character " + characterId + " not found"));
    }
}
