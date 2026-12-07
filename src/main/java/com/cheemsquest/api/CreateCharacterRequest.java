package com.cheemsquest.api;

import com.cheemsquest.engine.hero.CharacterClass;
import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public record CreateCharacterRequest(
        @Schema(example = "Cheems")
        @NotBlank
        @Size(max = 32)
        String name,

        @Schema(description = "Class for life. Omitted means WARRIOR.", example = "MAGE")
        CharacterClass characterClass) {

    CharacterClass classOrDefault() {
        return characterClass == null ? CharacterClass.WARRIOR : characterClass;
    }
}
