package com.cheemsquest.api;

import com.cheemsquest.domain.DialogueService;
import com.cheemsquest.domain.DialogueView;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ProblemDetail;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.UUID;

@RestController
@RequestMapping("/api/characters/{id}/npcs/{npc}")
@RequiredArgsConstructor
@PreAuthorize(SecurityConfig.OWNS_CHARACTER)
@ApiResponse(responseCode = "403", description = "The character belongs to another player",
        content = @Content(mediaType = "application/problem+json", schema = @Schema(implementation = ProblemDetail.class)))
@ApiResponse(responseCode = "404", description = "No such character, NPC or dialogue node",
        content = @Content(mediaType = "application/problem+json", schema = @Schema(implementation = ProblemDetail.class)))
@Tag(name = "NPCs", description = "Talk to the locals. Much gossip.")
class NpcController {

    private final DialogueService dialogueService;

    @PostMapping("/talk")
    @Operation(summary = "Start talking to an NPC",
            description = "The NPC must be in the character's location. What it says depends on the quests: "
                    + "the greeting is the first one whose quest condition holds, and lines with variants are "
                    + "picked at random.")
    @ApiResponse(responseCode = "200", description = "The NPC's line and the answers the character can give")
    @ApiResponse(responseCode = "409", description = "NPC elsewhere, in a fight or in a dungeon",
            content = @Content(mediaType = "application/problem+json", schema = @Schema(implementation = ProblemDetail.class)))
    DialogueView talk(@PathVariable UUID id, @PathVariable String npc) {
        return dialogueService.talk(id, npc);
    }

    @PostMapping("/answer")
    @Operation(summary = "Answer an NPC",
            description = "Picks an answer of the given dialogue node. Some answers accept or turn in a quest. "
                    + "An answer without a follow-up ends the conversation.")
    @ApiResponse(responseCode = "200", description = "The NPC's reply, with any rewards in the log")
    @ApiResponse(responseCode = "400", description = "Missing node or negative choice",
            content = @Content(mediaType = "application/problem+json", schema = @Schema(implementation = ProblemDetail.class)))
    @ApiResponse(responseCode = "409", description = "That answer is not available right now",
            content = @Content(mediaType = "application/problem+json", schema = @Schema(implementation = ProblemDetail.class)))
    DialogueView answer(@PathVariable UUID id, @PathVariable String npc, @Valid @RequestBody AnswerRequest request) {
        return dialogueService.answer(id, npc, request.node(), request.choice());
    }
}
