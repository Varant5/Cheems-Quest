package com.cheemsquest.domain;

import com.cheemsquest.engine.hero.CharacterClass;
import com.cheemsquest.engine.item.EquipmentSlot;
import com.cheemsquest.engine.item.Rarity;
import com.cheemsquest.persistence.GameCharacter;
import com.cheemsquest.persistence.Item;
import com.cheemsquest.persistence.Recipe;
import com.cheemsquest.persistence.RecipeIngredient;

import java.util.List;

public record WorkbenchView(String location, List<RecipeView> recipes) {

    public record RecipeView(
            String code,
            String name,
            String description,
            EquipmentSlot slot,
            Rarity rarity,
            CharacterClass requiredClass,
            BonusView bonus,
            List<IngredientView> ingredients,
            int craftable) {

        static RecipeView of(Recipe recipe, GameCharacter character) {
            Item result = recipe.getResult();
            List<IngredientView> ingredients = recipe.getIngredients().stream()
                    .map(ingredient -> IngredientView.of(ingredient, character))
                    .toList();
            return new RecipeView(recipe.getCode(), result.getName(), result.getDescription(), result.getSlot(),
                    result.getRarity(), result.getRequiredClass(), BonusView.of(result.bonus()), ingredients,
                    recipe.maxCrafts(character));
        }
    }

    public record IngredientView(String code, String name, Rarity rarity, int required, int owned) {

        static IngredientView of(RecipeIngredient ingredient, GameCharacter character) {
            Item item = ingredient.getItem();
            return new IngredientView(item.getCode(), item.getName(), item.getRarity(), ingredient.getQuantity(),
                    character.unequippedCopies(item.getCode()).size());
        }
    }

    static WorkbenchView of(GameCharacter character, List<Recipe> recipes) {
        return new WorkbenchView(character.getLocation().getName(),
                recipes.stream().map(recipe -> RecipeView.of(recipe, character)).toList());
    }
}
