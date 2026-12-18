package com.cheemsquest.api;

import com.cheemsquest.engine.skill.SkillType;
import com.fasterxml.jackson.annotation.JsonIgnore;
import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.AssertTrue;
import jakarta.validation.constraints.PositiveOrZero;

public record ActionRequest(
        @Schema(description = "Skill to use. Send either `skill` or `item`.", example = "BONK",
                allowableValues = {"BONK", "BITE", "BONKING_SPIN", "STUNNING_RESPECT", "STONKS", "BREAKTHROUGH", "RAGE",
                        "DEMOLISHING_STRIKE", "REFLECTING", "STAFF_HIT", "FIRE_BREATH", "FLAME_CIRCLE", "WATER_SPLASH",
                        "STORM", "EARTH_SPIKE", "SAND_STORM", "EARTHQUAKE", "THUNDER_STRIKE", "CHAIN_LIGHTNING",
                        "LIGHTNING_SPEED", "MANA_NAP", "CLAW_SWIPE", "DOUBLE_TAP", "FAST_ATTACK", "IN_THE_SHADOW",
                        "BACKSTAB", "TOXIC_FLASK", "SHANK", "STEAL", "PARALYZING_DART", "FLASH_BANG", "SNEAKY_STAB",
                        "FROM_THE_SHADOW"})
        SkillType skill,

        @Schema(description = "Code of a consumable from the inventory to use instead of a skill.",
                example = "CHEEMSBURGER")
        String item,

        @Schema(description = "Position of the enemy from the encounter's `enemies` list. "
                + "Optional for BONKING_SPIN, items or when only one enemy is standing.", example = "0")
        @PositiveOrZero
        Integer target) {

    @JsonIgnore
    @Schema(hidden = true)
    @AssertTrue(message = "send either a skill or an item")
    public boolean isSingleAction() {
        return (skill == null) != (item == null || item.isBlank());
    }
}
