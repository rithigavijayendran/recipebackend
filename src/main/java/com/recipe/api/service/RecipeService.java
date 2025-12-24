package com.recipe.api.service;

import com.recipe.api.dto.PaginatedResponse;
import com.recipe.api.dto.RecipeDTO;
import com.recipe.api.dto.SearchResponse;
import com.recipe.api.Model.Recipe;
import com.recipe.api.repository.RecipeRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
@Slf4j
@Transactional(readOnly = true)
public class RecipeService {

    private final RecipeRepository recipeRepository;

    public PaginatedResponse<RecipeDTO> getAllRecipes(int page, int limit) {
        if (page < 1) page = 1;
        if (limit < 1) limit = 10;
        if (limit > 100) limit = 100;
        Pageable pageable = PageRequest.of(
                page - 1,
                limit,
                Sort.by(Sort.Order.desc("rating").nullsLast())
        );

        Page<Recipe> recipePage = recipeRepository.findAll(pageable);

        List<RecipeDTO> recipeDTOs = recipePage.getContent()
                .stream()
                .map(this::convertToDTO)
                .collect(Collectors.toList());

        return PaginatedResponse.of(page, limit, recipePage.getTotalElements(), recipeDTOs);
    }

    public SearchResponse<RecipeDTO> searchRecipes(
            String title,
            String cuisine,
            String rating,
            String totalTime,
            String calories
    ) {

        Specification<Recipe> spec = Specification.where(null);

        if (title != null && !title.isEmpty()) {
            spec = spec.and(RecipeSpecification.titleContains(title));
        }

        if (cuisine != null && !cuisine.isEmpty()) {
            spec = spec.and(RecipeSpecification.cuisineEquals(cuisine));
        }

        if (rating != null && !rating.isEmpty()) {
            spec = spec.and(parseAndBuildNumericSpec(
                    rating,
                    RecipeSpecification::ratingGreaterThanOrEqual,
                    RecipeSpecification::ratingLessThanOrEqual,
                    this::parseDouble)
            );
        }

        if (totalTime != null && !totalTime.isEmpty()) {
            spec = spec.and(parseAndBuildNumericSpec(
                    totalTime,
                    RecipeSpecification::totalTimeGreaterThanOrEqual,
                    RecipeSpecification::totalTimeLessThanOrEqual,
                    this::parseInteger)
            );
        }

        if (calories != null && !calories.isEmpty()) {
            spec = spec.and(parseAndBuildNumericSpec(
                    calories,
                    RecipeSpecification::caloriesGreaterThanOrEqual,
                    RecipeSpecification::caloriesLessThanOrEqual,
                    this::parseDouble)
            );
        }

        Sort sort = Sort.by(Sort.Order.desc("rating").nullsLast());

        List<Recipe> recipes = recipeRepository.findAll(spec, sort);

        List<RecipeDTO> recipeDTOs = recipes.stream()
                .map(this::convertToDTO)
                .collect(Collectors.toList());

        return SearchResponse.of(recipeDTOs);
    }

    public RecipeDTO getRecipeById(Long id) {
        Recipe recipe = recipeRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Recipe not found with id: " + id));
        return convertToDTO(recipe);
    }

    private RecipeDTO convertToDTO(Recipe recipe) {
        return RecipeDTO.builder()
                .id(recipe.getId())
                .title(recipe.getTitle())
                .cuisine(recipe.getCuisine())
                .rating(recipe.getRating())
                .prepTime(recipe.getPrepTime())
                .cookTime(recipe.getCookTime())
                .totalTime(recipe.getTotalTime())
                .description(recipe.getDescription())
                .nutrients(recipe.getNutrients())
                .serves(recipe.getServes())
                .build();
    }

    @FunctionalInterface
    private interface SpecFunction<T> {
        Specification<Recipe> apply(T value);
    }

    @FunctionalInterface
    private interface ParserFunction<T> {
        T parse(String value);
    }

    private <T extends Number> Specification<Recipe> parseAndBuildNumericSpec(
            String input,
            SpecFunction<T> greaterThanOrEqualSpec,
            SpecFunction<T> lessThanOrEqualSpec,
            ParserFunction<T> parser
    ) {
        if (input == null || input.isEmpty()) {
            return Specification.where(null); // No filter needed
        }

        if (input.startsWith(">=")) {
            T value = parser.parse(input.substring(2));
            return greaterThanOrEqualSpec.apply(value);
        } else if (input.startsWith("<=")) {
            T value = parser.parse(input.substring(2));
            return lessThanOrEqualSpec.apply(value);
        } else if (input.startsWith("=")) {
            T value = parser.parse(input.substring(1));
            return greaterThanOrEqualSpec.apply(value)
                    .and(lessThanOrEqualSpec.apply(value));
        } else {
            T value = parser.parse(input);
            return greaterThanOrEqualSpec.apply(value);
        }
    }

    private Double parseDouble(String value) {
        try {
            return Double.parseDouble(value.trim());
        } catch (NumberFormatException e) {
            log.warn("Failed to parse double value: {}", value);
            return null;
        }
    }

    private Integer parseInteger(String value) {
        try {
            return Integer.parseInt(value.trim());
        } catch (NumberFormatException e) {

            return null;
        }
    }
}
