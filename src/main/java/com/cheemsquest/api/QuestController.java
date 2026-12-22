package com.cheemsquest.api;

import com.cheemsquest.domain.QuestService;
import com.cheemsquest.domain.QuestView;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ProblemDetail;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;
import java.util.UUID;

@RestController
@RequestMapping("/api/characters/{id}/quests")
@RequiredArgsConstructor
@PreAuthorize(SecurityConfig.OWNS_CHARACTER)
@ApiResponse(responseCode = "403", description = "The character belongs to another player",
        content = @Content(mediaType = "application/problem+json", schema = @Schema(implementation = ProblemDetail.class)))
@Tag(name = "Quests", description = "Much task. Very reward.")
class QuestController {

    private final QuestService questService;

    @GetMapping
    @Operation(summary = "List quests", description = "Quests this character has taken, plus those of givers in places it has visited, with their "
            + "status: LOCKED, AVAILABLE, ACTIVE, READY or COMPLETED. Quests are accepted and turned in by talking to "
            + "their giver.")
    @ApiResponse(responseCode = "200", description = "Quest log")
    @ApiResponse(responseCode = "404", description = "No such character",
            content = @Content(mediaType = "application/problem+json", schema = @Schema(implementation = ProblemDetail.class)))
    List<QuestView> list(@PathVariable UUID id) {
        return questService.list(id);
    }
}
