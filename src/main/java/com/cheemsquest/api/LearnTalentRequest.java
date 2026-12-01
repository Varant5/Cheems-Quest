package com.cheemsquest.api;

import com.cheemsquest.engine.skilltree.Talent;
import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotNull;

public record LearnTalentRequest(@Schema(example = "BUFF_PAWS") @NotNull Talent talent) {
}
