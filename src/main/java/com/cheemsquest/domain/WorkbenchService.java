package com.cheemsquest.domain;

import com.cheemsquest.persistence.GameCharacter;
import com.cheemsquest.persistence.GameCharacterRepository;
import com.cheemsquest.persistence.Item;
import com.cheemsquest.persistence.Recipe;
import com.cheemsquest.persistence.RecipeIngredient;
import com.cheemsquest.persistence.RecipeRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.UUID;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class WorkbenchService {

    private final GameCharacterRepository characters;
    private final RecipeRepository recipes;
    private final EncounterService encounterService;
    private final ItemRewards itemRewards;

    @Transactional(readOnly = true)
    public WorkbenchView get(UUID characterId) {
        return WorkbenchView.of(loadAtWorkbench(characterId), recipes.findAllByOrderByPosition());
    }

    @Transactional
    public CraftView craft(UUID characterId, String recipeCode, int quantity) {
        GameCharacter character = loadAtWorkbench(characterId);
        Recipe recipe = recipes.findById(recipeCode)
                .orElseThrow(() -> new NotFoundException("No recipe for " + recipeCode));
        Item result = recipe.getResult();
        int craftable = recipe.maxCrafts(character);
        if (quantity > craftable) {
            throw new GameRuleException(craftable == 0
                    ? "Not enough materials for " + result.getName() + ". Needs " + needs(recipe) + "."
                    : "Materials for " + craftable + " " + result.getName() + ", not " + quantity + ". Much math.");
        }
        GameLog log = new GameLog();
        for (int i = 0; i < quantity; i++) {
            recipe.getIngredients().forEach(ingredient ->
                    character.consume(ingredient.getItem().getCode(), ingredient.getQuantity()));
            itemRewards.grant(character, result,
                    "Crafted " + result.getName() + " (" + result.getRarity() + ")! Such craft.", log);
        }
        characters.flush();
        return new CraftView(log.lines(), WorkbenchView.of(character, recipes.findAllByOrderByPosition()));
    }

    private static String needs(Recipe recipe) {
        return recipe.getIngredients().stream()
                .map(WorkbenchService::describe)
                .collect(Collectors.joining(" + "));
    }

    private static String describe(RecipeIngredient ingredient) {
        String name = ingredient.getItem().getName();
        return ingredient.getQuantity() == 1 ? name : ingredient.getQuantity() + "x " + name;
    }

    private GameCharacter loadAtWorkbench(UUID characterId) {
        GameCharacter character = characters.findById(characterId)
                .orElseThrow(() -> new NotFoundException("Character " + characterId + " not found"));
        if (!character.getLocation().hasWorkbench()) {
            throw new GameRuleException("No workbench in " + character.getLocation().getName() + ". Such empty.");
        }
        if (encounterService.findActive(characterId).isPresent()) {
            throw new GameRuleException("No time for crafting mid-fight. Such danger!");
        }
        return character;
    }
}
