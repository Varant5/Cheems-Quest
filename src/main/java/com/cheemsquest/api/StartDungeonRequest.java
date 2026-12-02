package com.cheemsquest.api;

import com.cheemsquest.domain.DungeonService;
import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;

public record StartDungeonRequest(
        @Schema(example = "BONK_MINES") @NotBlank String dungeon,
        @Schema(example = "42", description = "Same seed, same dungeon. Leave out for a random one.")
        @Min(0) @Max(DungeonService.MAX_SEED) Long seed) {
}
