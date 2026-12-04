package com.cheemsquest.api;

import com.cheemsquest.domain.CraftView;
import com.cheemsquest.domain.WorkbenchService;
import com.cheemsquest.domain.WorkbenchView;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ProblemDetail;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.UUID;

@RestController
@RequestMapping("/api/characters/{id}/workbench")
@RequiredArgsConstructor
@PreAuthorize(SecurityConfig.OWNS_CHARACTER)
@ApiResponse(responseCode = "403", description = "The character belongs to another player",
        content = @Content(mediaType = "application/problem+json", schema = @Schema(implementation = ProblemDetail.class)))
@Tag(name = "Workbench", description = "Turn loot into better loot. Much craft.")
class WorkbenchController {

    private final WorkbenchService workbenchService;

    @GetMapping
    @Operation(summary = "List the recipes",
            description = "Recipes with the ingredients the character owns and how many copies can be crafted.")
    @ApiResponse(responseCode = "200", description = "Recipes")
    @ApiResponse(responseCode = "404", description = "No such character",
            content = @Content(mediaType = "application/problem+json", schema = @Schema(implementation = ProblemDetail.class)))
    @ApiResponse(responseCode = "409", description = "No workbench here or the character is in a fight",
            content = @Content(mediaType = "application/problem+json", schema = @Schema(implementation = ProblemDetail.class)))
    WorkbenchView get(@PathVariable UUID id) {
        return workbenchService.get(id);
    }

    @PostMapping("/craft")
    @Operation(summary = "Craft items",
            description = "Consumes unequipped ingredients and puts the crafted items into the inventory.")
    @ApiResponse(responseCode = "200", description = "Crafted, with the log and the updated recipes")
    @ApiResponse(responseCode = "400", description = "Invalid request",
            content = @Content(mediaType = "application/problem+json", schema = @Schema(implementation = ProblemDetail.class)))
    @ApiResponse(responseCode = "404", description = "No such character or recipe",
            content = @Content(mediaType = "application/problem+json", schema = @Schema(implementation = ProblemDetail.class)))
    @ApiResponse(responseCode = "409", description = "No workbench here, in a fight or not enough ingredients",
            content = @Content(mediaType = "application/problem+json", schema = @Schema(implementation = ProblemDetail.class)))
    CraftView craft(@PathVariable UUID id, @Valid @RequestBody CraftRequest request) {
        return workbenchService.craft(id, request.code(), request.quantity());
    }
}
