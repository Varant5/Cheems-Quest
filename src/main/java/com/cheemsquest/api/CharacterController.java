package com.cheemsquest.api;

import com.cheemsquest.domain.CharacterService;
import com.cheemsquest.domain.CharacterView;
import com.cheemsquest.domain.MoveView;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ProblemDetail;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.servlet.support.ServletUriComponentsBuilder;

import java.net.URI;
import java.util.List;
import java.util.UUID;

@RestController
@RequestMapping("/api/characters")
@RequiredArgsConstructor
@Tag(name = "Characters", description = "Create Cheems and walk around the world")
class CharacterController {

    private final CharacterService characterService;

    @PostMapping
    @Operation(summary = "Create a character",
            description = "The character starts in Cheems' Doghouse. The class can never change.")
    @ApiResponse(responseCode = "201", description = "Character created")
    @ApiResponse(responseCode = "400", description = "Invalid name or class",
            content = @Content(mediaType = "application/problem+json", schema = @Schema(implementation = ProblemDetail.class)))
    ResponseEntity<CharacterView> create(@AuthenticationPrincipal Jwt jwt,
                                         @Valid @RequestBody CreateCharacterRequest request) {
        CharacterView character = characterService.create(playerId(jwt), request.name(), request.classOrDefault());
        URI location = ServletUriComponentsBuilder.fromCurrentRequest()
                .path("/{id}")
                .buildAndExpand(character.id())
                .toUri();
        return ResponseEntity.created(location).body(character);
    }

    @GetMapping
    @Operation(summary = "List my characters", description = "Every character of the logged-in player, oldest first.")
    @ApiResponse(responseCode = "200", description = "Characters")
    List<CharacterView> list(@AuthenticationPrincipal Jwt jwt) {
        return characterService.list(playerId(jwt));
    }

    @GetMapping("/{id}")
    @PreAuthorize(SecurityConfig.OWNS_CHARACTER)
    @Operation(summary = "Get a character", description = "Stats, HP and the current location with its exits.")
    @ApiResponse(responseCode = "200", description = "Character found")
    @ApiResponse(responseCode = "403", description = "The character belongs to another player",
            content = @Content(mediaType = "application/problem+json", schema = @Schema(implementation = ProblemDetail.class)))
    @ApiResponse(responseCode = "404", description = "No such character",
            content = @Content(mediaType = "application/problem+json", schema = @Schema(implementation = ProblemDetail.class)))
    CharacterView get(@PathVariable UUID id) {
        return characterService.get(id);
    }

    @PostMapping("/{id}/move")
    @PreAuthorize(SecurityConfig.OWNS_CHARACTER)
    @Operation(summary = "Move in a direction",
            description = "Entering a dangerous location may start a fight: check `encounter` in the response. "
                    + "Entering Cheems' Doghouse restores HP.")
    @ApiResponse(responseCode = "200", description = "Moved")
    @ApiResponse(responseCode = "403", description = "The character belongs to another player",
            content = @Content(mediaType = "application/problem+json", schema = @Schema(implementation = ProblemDetail.class)))
    @ApiResponse(responseCode = "404", description = "No such character",
            content = @Content(mediaType = "application/problem+json", schema = @Schema(implementation = ProblemDetail.class)))
    @ApiResponse(responseCode = "409", description = "No exit that way, or the character is in a fight",
            content = @Content(mediaType = "application/problem+json", schema = @Schema(implementation = ProblemDetail.class)))
    MoveView move(@PathVariable UUID id, @Valid @RequestBody MoveRequest request) {
        return characterService.move(id, request.direction());
    }

    @PostMapping("/{id}/travel")
    @PreAuthorize(SecurityConfig.OWNS_CHARACTER)
    @Operation(summary = "Travel by waypoint",
            description = "Jumps from the safehouse the character stands in to another safehouse it has already "
                    + "visited. No fights on the way. The last safehouse entered is where the character wakes up "
                    + "after fainting.")
    @ApiResponse(responseCode = "200", description = "Travelled")
    @ApiResponse(responseCode = "400", description = "Missing destination",
            content = @Content(mediaType = "application/problem+json", schema = @Schema(implementation = ProblemDetail.class)))
    @ApiResponse(responseCode = "403", description = "The character belongs to another player",
            content = @Content(mediaType = "application/problem+json", schema = @Schema(implementation = ProblemDetail.class)))
    @ApiResponse(responseCode = "404", description = "No such character or location",
            content = @Content(mediaType = "application/problem+json", schema = @Schema(implementation = ProblemDetail.class)))
    @ApiResponse(responseCode = "409", description = "Not standing in a safehouse, destination unknown or without a "
            + "waypoint, or the character is in a fight or a dungeon",
            content = @Content(mediaType = "application/problem+json", schema = @Schema(implementation = ProblemDetail.class)))
    MoveView travel(@PathVariable UUID id, @Valid @RequestBody TravelRequest request) {
        return characterService.travel(id, request.destination());
    }

    private static UUID playerId(Jwt jwt) {
        return UUID.fromString(jwt.getSubject());
    }
}
