package com.recipe.api.service;
import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.recipe.api.Model.Recipe;
import com.recipe.api.repository.RecipeRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.CommandLineRunner;
import org.springframework.context.annotation.Profile;
import org.springframework.core.io.Resource;
import org.springframework.core.io.ResourceLoader;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import java.io.IOException;
import java.io.InputStream;
import java.util.*;

@Service
@RequiredArgsConstructor
@Profile("!test")
@Slf4j
public class DataLoaderService implements CommandLineRunner {
    private final RecipeRepository recipeRepository;
    private final ResourceLoader resourceLoader;
    private final ObjectMapper objectMapper;

    @Value("${app.recipe.json-file-path}")
    private String jsonFilePath;

    @Value("${app.recipe.load-on-startup:true}")
    private boolean loadOnStartup;

    @Override
    @Transactional
    public void run(String... args) {
        if (loadOnStartup && recipeRepository.count() == 0) {
            try {
                loadRecipesFromJson();
            } catch (Exception e) {
                throw new RuntimeException("Failed to initialize database with recipe data", e);
            }
        } else {
            log.info("Skipping data load. Database already contains {} recipes", recipeRepository.count());
        }
    }

    @Transactional
    public void loadRecipesFromJson() throws IOException {
        Resource resource = resourceLoader.getResource(jsonFilePath);

        if (!resource.exists()) {
            log.warn("Recipe JSON file not found at: {}", jsonFilePath);
            return;
        }

        try (InputStream inputStream = resource.getInputStream()) {
            JsonNode rootNode = objectMapper.readTree(inputStream);
            List<Recipe> recipes = new ArrayList<>();
            if (rootNode.isArray()) {
                for (JsonNode node : rootNode) {
                    Recipe recipe = parseRecipeNode(node);
                    if (recipe != null) {
                        recipes.add(recipe);
                    }
                }
            } else {
                Recipe recipe = parseRecipeNode(rootNode);
                if (recipe != null) {
                    recipes.add(recipe);
                }
            }
            if (!recipes.isEmpty()) {
                recipeRepository.saveAll(recipes);
                log.info("Loaded {} recipes into database", recipes.size());
            }
        }
    }
    private Recipe parseRecipeNode(JsonNode node) {
        try {
            Recipe recipe = new Recipe();
            recipe.setCuisine(getTextValue(node, "cuisine"));
            recipe.setTitle(getTextValue(node, "title"));
            recipe.setDescription(getTextValue(node, "description"));
            recipe.setServes(getTextValue(node, "serves"));

            recipe.setRating(parseDoubleWithNaNHandling(node, "rating"));
            recipe.setPrepTime(parseIntegerWithNaNHandling(node, "prep_time"));
            recipe.setCookTime(parseIntegerWithNaNHandling(node, "cook_time"));
            recipe.setTotalTime(parseIntegerWithNaNHandling(node, "total_time"));

            if (node.has("nutrients") && !node.get("nutrients").isNull()) {
                Map<String, Object> nutrients = objectMapper.convertValue(
                        node.get("nutrients"),
                        new TypeReference<Map<String, Object>>() {}
                );
                recipe.setNutrients(nutrients);
            }

            return recipe;

        } catch (Exception e) {
            log.error("Failed to parse recipe node", e);
            return null;
        }
    }
    private String getTextValue(JsonNode node, String fieldName) {
        if (node.has(fieldName) && !node.get(fieldName).isNull()) {
            return node.get(fieldName).asText();
        }
        return null;
    }
    private Double parseDoubleWithNaNHandling(JsonNode node, String fieldName) {
        if (!node.has(fieldName) || node.get(fieldName).isNull()) {
            return null;
        }
        JsonNode fieldNode = node.get(fieldName);
        if (fieldNode.isTextual()) {
            String textValue = fieldNode.asText();
            if ("NaN".equalsIgnoreCase(textValue) || "null".equalsIgnoreCase(textValue)) {
                return null;
            }
            try {
                return Double.parseDouble(textValue);
            } catch (NumberFormatException e) {
                log.warn("Invalid double value for {}: {}", fieldName, textValue);
                return null;
            }
        }
        if (fieldNode.isNumber()) {
            double value = fieldNode.asDouble();
            if (Double.isNaN(value) || Double.isInfinite(value)) {
                return null;
            }
            return value;
        }

        return null;
    }
    private Integer parseIntegerWithNaNHandling(JsonNode node, String fieldName) {
        if (!node.has(fieldName) || node.get(fieldName).isNull()) {
            return null;
        }

        JsonNode fieldNode = node.get(fieldName);
        if (fieldNode.isTextual()) {
            String textValue = fieldNode.asText();
            if ("NaN".equalsIgnoreCase(textValue) || "null".equalsIgnoreCase(textValue)) {
                return null;
            }
            try {
                return Integer.parseInt(textValue);
            } catch (NumberFormatException e) {
                log.warn("Invalid integer value for {}: {}", fieldName, textValue);
                return null;
            }
        }
        if (fieldNode.isNumber()) {
            return fieldNode.asInt();
        }

        return null;
    }
}
