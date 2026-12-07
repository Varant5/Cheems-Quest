package com.cheemsquest.api;

import com.cheemsquest.domain.AttributeService;
import com.cheemsquest.domain.AttributesView;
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
@RequestMapping("/api/characters/{id}/attributes")
@RequiredArgsConstructor
@PreAuthorize(SecurityConfig.OWNS_CHARACTER)
@ApiResponse(responseCode = "403", description = "The character belongs to another player",
        content = @Content(mediaType = "application/problem+json", schema = @Schema(implementation = ProblemDetail.class)))
@ApiResponse(responseCode = "404", description = "No such character",
        content = @Content(mediaType = "application/problem+json", schema = @Schema(implementation = ProblemDetail.class)))
@Tag(name = "Attributes", description = "Spend attribute points on strength, agility, intelligence, vitality and luck")
class AttributeController {

    private final AttributeService attributeService;

    @GetMapping
    @Operation(summary = "Show attributes and combat stats",
            description = "Attributes include gear. Each level after the first gives two attribute points.")
    @ApiResponse(responseCode = "200", description = "Attributes and derived combat stats")
    AttributesView get(@PathVariable UUID id) {
        return attributeService.get(id);
    }

    @PostMapping("/allocate")
    @Operation(summary = "Allocate attribute points",
            description = "Adds the given points; several attributes can be raised at once. Raising vitality "
                    + "also heals by the max HP gained.")
    @ApiResponse(responseCode = "200", description = "Allocated, updated attributes")
    @ApiResponse(responseCode = "400", description = "Negative values or nothing to allocate",
            content = @Content(mediaType = "application/problem+json", schema = @Schema(implementation = ProblemDetail.class)))
    @ApiResponse(responseCode = "409", description = "In a fight or not enough attribute points",
            content = @Content(mediaType = "application/problem+json", schema = @Schema(implementation = ProblemDetail.class)))
    AttributesView allocate(@PathVariable UUID id, @Valid @RequestBody AllocateAttributesRequest request) {
        return attributeService.allocate(id, request.points());
    }

    @PostMapping("/reset")
    @Operation(summary = "Reset attributes",
            description = "Refunds every allocated attribute point. Only in Cheems' Doghouse, costs `resetCost` gold "
                    + "(20 per allocated point). Doge Coin bonuses stay. Current HP is capped if max HP drops.")
    @ApiResponse(responseCode = "200", description = "Reset, updated attributes")
    @ApiResponse(responseCode = "409", description = "In a fight, not at home, nothing allocated or not enough gold",
            content = @Content(mediaType = "application/problem+json", schema = @Schema(implementation = ProblemDetail.class)))
    AttributesView reset(@PathVariable UUID id) {
        return attributeService.reset(id);
    }
}
