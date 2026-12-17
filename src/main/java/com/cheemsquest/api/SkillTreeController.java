package com.cheemsquest.api;

import com.cheemsquest.domain.SkillTreeService;
import com.cheemsquest.domain.SkillTreeView;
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
@RequestMapping("/api/characters/{id}/skill-tree")
@RequiredArgsConstructor
@PreAuthorize(SecurityConfig.OWNS_CHARACTER)
@ApiResponse(responseCode = "403", description = "The character belongs to another player",
        content = @Content(mediaType = "application/problem+json", schema = @Schema(implementation = ProblemDetail.class)))
@ApiResponse(responseCode = "404", description = "No such character",
        content = @Content(mediaType = "application/problem+json", schema = @Schema(implementation = ProblemDetail.class)))
@Tag(name = "Skill tree", description = "Spend skill points on new skills and passives")
class SkillTreeController {

    private final SkillTreeService skillTreeService;

    @GetMapping
    @Operation(summary = "Show the skill tree",
            description = "Every talent with its state and links. Bonk is always learned; each level after the "
                    + "first gives one skill point, and a talent can be learned next to any learned one.")
    @ApiResponse(responseCode = "200", description = "Skill tree")
    SkillTreeView get(@PathVariable UUID id) {
        return skillTreeService.get(id);
    }

    @PostMapping("/learn")
    @Operation(summary = "Learn a talent", description = "Spends one skill point.")
    @ApiResponse(responseCode = "200", description = "Learned, updated skill tree")
    @ApiResponse(responseCode = "400", description = "Invalid request",
            content = @Content(mediaType = "application/problem+json", schema = @Schema(implementation = ProblemDetail.class)))
    @ApiResponse(responseCode = "409", description = "In a fight, already learned, locked or no skill points left",
            content = @Content(mediaType = "application/problem+json", schema = @Schema(implementation = ProblemDetail.class)))
    SkillTreeView learn(@PathVariable UUID id, @Valid @RequestBody LearnTalentRequest request) {
        return skillTreeService.learn(id, request.talent());
    }

    @PostMapping("/upgrade")
    @Operation(summary = "Upgrade a learned skill",
            description = "Spends one skill point to raise a learned skill by one rank, up to its `maxRank`. "
                    + "Every rank above the first adds 15% damage.")
    @ApiResponse(responseCode = "200", description = "Upgraded, updated skill tree")
    @ApiResponse(responseCode = "400", description = "Invalid request",
            content = @Content(mediaType = "application/problem+json", schema = @Schema(implementation = ProblemDetail.class)))
    @ApiResponse(responseCode = "409", description = "In a fight, not learned, already maxed or no skill points left",
            content = @Content(mediaType = "application/problem+json", schema = @Schema(implementation = ProblemDetail.class)))
    SkillTreeView upgrade(@PathVariable UUID id, @Valid @RequestBody LearnTalentRequest request) {
        return skillTreeService.upgrade(id, request.talent());
    }

    @PostMapping("/reset")
    @Operation(summary = "Reset the skill tree",
            description = "Forgets every learned talent and refunds the skill points. Only in Cheems' Doghouse, "
                    + "costs `resetCost` gold (25 per spent point). Current HP is capped if max HP drops.")
    @ApiResponse(responseCode = "200", description = "Reset, updated skill tree")
    @ApiResponse(responseCode = "409", description = "In a fight, not at home, nothing learned or not enough gold",
            content = @Content(mediaType = "application/problem+json", schema = @Schema(implementation = ProblemDetail.class)))
    SkillTreeView reset(@PathVariable UUID id) {
        return skillTreeService.reset(id);
    }
}
