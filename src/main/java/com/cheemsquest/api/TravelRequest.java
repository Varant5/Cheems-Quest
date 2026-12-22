package com.cheemsquest.api;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotBlank;

public record TravelRequest(@Schema(example = "VILLAGE_SQUARE") @NotBlank String destination) {
}
