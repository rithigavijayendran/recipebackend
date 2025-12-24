package com.recipe.api.controller;

import com.recipe.api.dto.PaginatedResponse;
import com.recipe.api.dto.RecipeDTO;
import com.recipe.api.dto.SearchResponse;
import com.recipe.api.service.RecipeService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/recipes")
@RequiredArgsConstructor
@Slf4j
@Tag(name = "Recipe API", description = "APIs for managing and searching recipes")
@CrossOrigin(origins = "${app.cors.allowed-origins}")
public class RecipeController {
    private final RecipeService recipeService;
    @GetMapping
    @Operation(
            summary = "Get all recipes",
            description = "Retrieve all recipes with pagination and sorted by rating in descending order"
    )
    public ResponseEntity<PaginatedResponse<RecipeDTO>> getAllRecipes(
            @Parameter(description = "Page number (starts from 1)")
            @RequestParam(defaultValue = "1") int page,

            @Parameter(description = "Number of recipes per page (max: 100)")
            @RequestParam(defaultValue = "10") int limit
    ) {
        log.info("GET /api/recipes - page: {}, limit: {}", page, limit);
        PaginatedResponse<RecipeDTO> response = recipeService.getAllRecipes(page, limit);
        return ResponseEntity.ok(response);
    }

    @GetMapping("/search")
    @Operation(
            summary = "Search recipes",
            description = "Search recipes with multiple filters. ")
    public ResponseEntity<SearchResponse<RecipeDTO>> searchRecipes(
            @Parameter(description = "Search by recipe title")
            @RequestParam(required = false) String title,
            @Parameter(description = "Filter by cuisine")
            @RequestParam(required = false) String cuisine,
            @Parameter(description = "Filter by rating.")
            @RequestParam(required = false) String rating,
            @Parameter(description = "Filter by total time in minutes.")
            @RequestParam(name = "total_time", required = false) String totalTime,
            @Parameter(description = "Filter by calories.")
            @RequestParam(required = false) String calories
    ) {
        log.info("GET /api/recipes/search - title: {}, cuisine: {}, rating: {}, totalTime: {}, calories: {}",
                title, cuisine, rating, totalTime, calories);
        SearchResponse<RecipeDTO> response = recipeService.searchRecipes(
                title, cuisine, rating, totalTime, calories
        );
        return ResponseEntity.ok(response);
    }

    @GetMapping("/{id}")
    @Operation(
            summary = "Get recipe by ID",
            description = "Retrieve detailed information about a specific recipe"
    )
    public ResponseEntity<RecipeDTO> getRecipeById(
            @Parameter(description = "Recipe ID")
            @PathVariable Long id
    ) {
        log.info("GET /api/recipes/{}", id);
        RecipeDTO recipe = recipeService.getRecipeById(id);
        return ResponseEntity.ok(recipe);
    }

    @GetMapping("/health")
    @Operation(summary = "Health check", description = "Check if the API is running")
    public ResponseEntity<String> healthCheck() {
        return ResponseEntity.ok("Recipe API is running!");
    }
}
