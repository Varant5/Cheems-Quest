package com.cheemsquest.api;

import com.cheemsquest.domain.HealView;
import com.cheemsquest.domain.HealerService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ProblemDetail;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import java.util.UUID;

@RestController
@RequestMapping("/api/characters/{id}/heal")
@RequiredArgsConstructor
@PreAuthorize(SecurityConfig.OWNS_CHARACTER)
@ApiResponse(responseCode = "403", description = "The character belongs to another player",
        content = @Content(mediaType = "application/problem+json", schema = @Schema(implementation = ProblemDetail.class)))
@Tag(name = "Healer", description = "Pay a healer for HP. Much tea.")
class HealerController {

    private final HealerService healerService;

    @PostMapping
    @Operation(summary = "Pay the healer",
            description = "Heals missing HP for the location's price per HP. With too little gold, heals as much as "
                    + "the character can afford.")
    @ApiResponse(responseCode = "200", description = "Healed, with HP and gold after paying")
    @ApiResponse(responseCode = "404", description = "No such character",
            content = @Content(mediaType = "application/problem+json", schema = @Schema(implementation = ProblemDetail.class)))
    @ApiResponse(responseCode = "409", description = "No healer here, in a fight, full HP or not enough gold for 1 HP",
            content = @Content(mediaType = "application/problem+json", schema = @Schema(implementation = ProblemDetail.class)))
    HealView heal(@PathVariable UUID id) {
        return healerService.heal(id);
    }
}
