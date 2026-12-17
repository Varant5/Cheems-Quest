package com.cheemsquest.domain;

import com.cheemsquest.engine.skilltree.SkillTree;
import com.cheemsquest.engine.skilltree.Talent;
import com.cheemsquest.persistence.GameCharacter;
import com.cheemsquest.persistence.GameCharacterRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.UUID;

@Service
@RequiredArgsConstructor
public class SkillTreeService {

    private final GameCharacterRepository characters;
    private final EncounterService encounterService;

    @Transactional(readOnly = true)
    public SkillTreeView get(UUID characterId) {
        return SkillTreeView.from(load(characterId));
    }

    @Transactional
    public SkillTreeView learn(UUID characterId, Talent talent) {
        GameCharacter character = load(characterId);
        if (encounterService.findActive(characterId).isPresent()) {
            throw new GameRuleException("No time to study mid-fight. Such danger!");
        }
        SkillTree tree = character.skillTree();
        if (!tree.contains(talent)) {
            throw new GameRuleException(talent.displayName() + " is not in the "
                    + character.getCharacterClass().displayName() + " skill tree. Such confuse.");
        }
        switch (tree.state(talent, character.learnedTalents())) {
            case LEARNED -> throw new GameRuleException(character.getName() + " already knows "
                    + talent.displayName() + ". Much smart.");
            case LOCKED -> throw new GameRuleException(talent.displayName()
                    + " is too far away. Learn a talent next to it first.");
            case AVAILABLE -> {
            }
        }
        if (character.skillPoints() < 1) {
            throw new GameRuleException("No skill points left. Bonk more, level up.");
        }
        character.learn(talent);
        return SkillTreeView.from(character);
    }

    @Transactional
    public SkillTreeView upgrade(UUID characterId, Talent talent) {
        GameCharacter character = load(characterId);
        if (encounterService.findActive(characterId).isPresent()) {
            throw new GameRuleException("No time to practice mid-fight. Such danger!");
        }
        SkillTree tree = character.skillTree();
        if (!tree.contains(talent)) {
            throw new GameRuleException(talent.displayName() + " is not in the "
                    + character.getCharacterClass().displayName() + " skill tree. Such confuse.");
        }
        int rank = character.rankOf(talent);
        if (rank == 0) {
            throw new GameRuleException(character.getName() + " has to learn " + talent.displayName()
                    + " before upgrading it.");
        }
        if (rank >= talent.maxRank()) {
            throw new GameRuleException(talent.displayName() + " is already at rank " + rank + ". Much mastery.");
        }
        if (character.skillPoints() < 1) {
            throw new GameRuleException("No skill points left. Bonk more, level up.");
        }
        character.upgrade(talent);
        return SkillTreeView.from(character);
    }

    @Transactional
    public SkillTreeView reset(UUID characterId) {
        GameCharacter character = load(characterId);
        if (encounterService.findActive(characterId).isPresent()) {
            throw new GameRuleException("No time to forget things mid-fight. Such danger!");
        }
        if (!GameRules.HOME_LOCATION.equals(character.getLocation().getCode())) {
            throw new GameRuleException("Only the Doghouse is cozy enough to forget things. Go home first.");
        }
        if (character.spentSkillPoints() == 0) {
            throw new GameRuleException("Nothing to forget. Such empty head.");
        }
        int cost = SkillTreeView.resetCost(character);
        if (character.getGold() < cost) {
            throw new GameRuleException("Forgetting costs " + cost + " gold. Much poor.");
        }
        character.spendGold(cost);
        character.forgetTalents();
        return SkillTreeView.from(character);
    }

    private GameCharacter load(UUID characterId) {
        return characters.findById(characterId)
                .orElseThrow(() -> new NotFoundException("Character " + characterId + " not found"));
    }
}
