package com.cheemsquest.api;

import com.cheemsquest.engine.attribute.Attributes;
import com.fasterxml.jackson.annotation.JsonIgnore;
import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.AssertTrue;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.PositiveOrZero;

public record AllocateAttributesRequest(
        @Schema(description = "Points to add to strength. Omitted attributes get 0.", example = "1")
        @PositiveOrZero @Max(MAX_POINTS) Integer strength,

        @Schema(example = "0")
        @PositiveOrZero @Max(MAX_POINTS) Integer agility,

        @Schema(example = "0")
        @PositiveOrZero @Max(MAX_POINTS) Integer intelligence,

        @Schema(example = "1")
        @PositiveOrZero @Max(MAX_POINTS) Integer vitality,

        @Schema(example = "0")
        @PositiveOrZero @Max(MAX_POINTS) Integer luck) {

    static final int MAX_POINTS = 999;

    @JsonIgnore
    @Schema(hidden = true)
    @AssertTrue(message = "allocate at least one point")
    public boolean isNotEmpty() {
        return orZero(strength) + orZero(agility) + orZero(intelligence) + orZero(vitality) + orZero(luck) > 0;
    }

    Attributes points() {
        return new Attributes(orZero(strength), orZero(agility), orZero(intelligence), orZero(vitality), orZero(luck));
    }

    private static int orZero(Integer points) {
        return points == null ? 0 : points;
    }
}
