package com.cheemsquest.domain;

import com.cheemsquest.engine.hero.CharacterClass;
import com.cheemsquest.persistence.GameCharacter;

import java.util.Set;
import java.util.UUID;

public record CharacterView(
        UUID id,
        String name,
        CharacterClass characterClass,
        int level,
        int experience,
        int experienceForNextLevel,
        int hp,
        int maxHp,
        StatsView stats,
        int gold,
        int skillPoints,
        LocationView location) {

    static CharacterView from(GameCharacter character, Set<String> completedQuestCodes) {
        return new CharacterView(
                character.getId(),
                character.getName(),
                character.getCharacterClass(),
                character.getLevel(),
                character.getExperience(),
                character.experienceForNextLevel(),
                character.getCurrentHp(),
                character.stats().maxHp(),
                StatsView.of(character),
                character.getGold(),
                character.skillPoints(),
                LocationView.of(character, completedQuestCodes));
    }
}
