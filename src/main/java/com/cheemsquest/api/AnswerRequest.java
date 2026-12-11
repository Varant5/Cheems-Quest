package com.cheemsquest.api;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

public record AnswerRequest(
        @Schema(example = "OWNER_GREETING") @NotBlank String node,
        @Schema(example = "0") @NotNull @Min(0) Integer choice) {
}
