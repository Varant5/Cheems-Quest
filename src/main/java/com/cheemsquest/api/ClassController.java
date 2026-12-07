package com.cheemsquest.api;

import com.cheemsquest.domain.ClassService;
import com.cheemsquest.domain.ClassView;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/api/classes")
@RequiredArgsConstructor
@Tag(name = "Classes", description = "Pick a path: bonk, magic or sneak")
class ClassController {

    private final ClassService classService;

    @GetMapping
    @Operation(summary = "List character classes",
            description = "Main attribute, starting attributes and stats, and what each attribute point gives.")
    @ApiResponse(responseCode = "200", description = "All classes")
    List<ClassView> list() {
        return classService.list();
    }
}
