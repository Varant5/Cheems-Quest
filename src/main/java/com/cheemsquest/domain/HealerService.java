package com.cheemsquest.domain;

import com.cheemsquest.persistence.GameCharacter;
import com.cheemsquest.persistence.GameCharacterRepository;
import com.cheemsquest.persistence.Location;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import java.util.UUID;

@Service
@RequiredArgsConstructor
public class HealerService {

    private final GameCharacterRepository characters;
    private final EncounterService encounterService;

    @Transactional
    public HealView heal(UUID characterId) {
        GameCharacter character = characters.findById(characterId)
                .orElseThrow(() -> new NotFoundException("Character " + characterId + " not found"));
        Location location = character.getLocation();
        int price = location.healPricePerHp()
                .orElseThrow(() -> new GameRuleException("No healer in " + location.getName() + ". Much ouch."));
        if (encounterService.findActive(characterId).isPresent()) {
            throw new GameRuleException("No time for tea mid-fight. Such danger!");
        }
        int maxHp = character.stats().maxHp();
        int missing = maxHp - character.getCurrentHp();
        if (missing == 0) {
            throw new GameRuleException(character.getName() + " is already at full HP. Such healthy.");
        }
        int healed = Math.min(missing, character.getGold() / price);
        if (healed == 0) {
            throw new GameRuleException("Healing costs " + price + " gold per HP, have " + character.getGold()
                    + ". Much poor.");
        }
        int cost = healed * price;
        character.spendGold(cost);
        character.updateHp(character.getCurrentHp() + healed);
        String message = healed == missing
                ? "The monk pours a cup of calm tea. +" + healed + " HP for " + cost + " gold. Much peace."
                : "The monk pours half a cup. +" + healed + " HP for " + cost + " gold. Come back with more gold.";
        return new HealView(message, healed, cost, character.getCurrentHp(), maxHp, character.getGold());
    }
}
