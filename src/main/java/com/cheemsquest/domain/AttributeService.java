package com.cheemsquest.domain;

import com.cheemsquest.engine.attribute.Attributes;
import com.cheemsquest.persistence.GameCharacter;
import com.cheemsquest.persistence.GameCharacterRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.UUID;

@Service
@RequiredArgsConstructor
public class AttributeService {

    private final GameCharacterRepository characters;
    private final EncounterService encounterService;

    @Transactional(readOnly = true)
    public AttributesView get(UUID characterId) {
        return AttributesView.from(load(characterId));
    }

    @Transactional
    public AttributesView allocate(UUID characterId, Attributes points) {
        GameCharacter character = load(characterId);
        if (encounterService.findActive(characterId).isPresent()) {
            throw new GameRuleException("No time to train mid-fight. Such danger!");
        }
        int available = character.attributePoints();
        if (points.total() > available) {
            throw new GameRuleException("Not enough attribute points: need " + points.total() + ", have "
                    + available + ". Bonk more, level up.");
        }
        character.allocate(points);
        return AttributesView.from(character);
    }

    @Transactional
    public AttributesView reset(UUID characterId) {
        GameCharacter character = load(characterId);
        if (encounterService.findActive(characterId).isPresent()) {
            throw new GameRuleException("No time to unlearn workouts mid-fight. Such danger!");
        }
        if (!GameRules.HOME_LOCATION.equals(character.getLocation().getCode())) {
            throw new GameRuleException("Only the Doghouse is cozy enough to forget workouts. Go home first.");
        }
        if (character.allocatedAttributes().total() == 0) {
            throw new GameRuleException("No attribute points to take back. Such untrained.");
        }
        int cost = AttributesView.resetCost(character);
        if (character.getGold() < cost) {
            throw new GameRuleException("Untraining costs " + cost + " gold. Much poor.");
        }
        character.spendGold(cost);
        character.forgetAttributes();
        return AttributesView.from(character);
    }

    private GameCharacter load(UUID characterId) {
        return characters.findById(characterId)
                .orElseThrow(() -> new NotFoundException("Character " + characterId + " not found"));
    }
}
