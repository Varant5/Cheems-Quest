package com.cheemsquest.persistence;

import jakarta.persistence.CollectionTable;
import jakarta.persistence.Column;
import jakarta.persistence.ElementCollection;
import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.OrderBy;
import jakarta.persistence.Table;
import lombok.AccessLevel;
import lombok.Getter;
import lombok.NoArgsConstructor;
import org.hibernate.annotations.Immutable;

import java.util.ArrayList;
import java.util.List;

@Entity
@Table(name = "recipe")
@Immutable
@Getter
@NoArgsConstructor(access = AccessLevel.PROTECTED)
public class Recipe {

    @Id
    @Column(name = "item_code")
    private String code;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "item_code", insertable = false, updatable = false)
    private Item result;

    @Column(nullable = false)
    private int position;

    @ElementCollection
    @CollectionTable(name = "recipe_ingredient", joinColumns = @JoinColumn(name = "recipe_code"))
    @OrderBy("position")
    private List<RecipeIngredient> ingredients = new ArrayList<>();

    public int maxCrafts(GameCharacter character) {
        return ingredients.stream()
                .mapToInt(ingredient -> character.unequippedCopies(ingredient.getItem().getCode()).size()
                        / ingredient.getQuantity())
                .min()
                .orElse(0);
    }
}
