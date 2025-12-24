package com.recipe.api.service;

import com.recipe.api.Model.Recipe;
import jakarta.persistence.criteria.*;
import org.springframework.data.jpa.domain.Specification;

public class RecipeSpecification {
    public static Specification<Recipe> titleContains(String title) {
        return (root, query, cb) -> {
            if (title == null || title.isEmpty()) {
                return cb.conjunction();
            }
            return cb.like(cb.lower(root.get("title")), "%" + title.toLowerCase() + "%");
        };
    }
    public static Specification<Recipe> cuisineEquals(String cuisine) {
        return (root, query, cb) -> {
            if (cuisine == null || cuisine.isEmpty()) {
                return cb.conjunction();
            }
            return cb.equal(cb.lower(root.get("cuisine")), cuisine.toLowerCase());
        };
    }
    public static Specification<Recipe> ratingGreaterThanOrEqual(Double rating) {
        return (root, query, cb) -> {
            if (rating == null) {
                return cb.conjunction();
            }
            return cb.greaterThanOrEqualTo(root.get("rating"), rating);
        };
    }

    public static Specification<Recipe> ratingLessThanOrEqual(Double rating) {
        return (root, query, cb) -> {
            if (rating == null) {
                return cb.conjunction();
            }
            return cb.lessThanOrEqualTo(root.get("rating"), rating);
        };
    }

    public static Specification<Recipe> totalTimeGreaterThanOrEqual(Integer time) {
        return (root, query, cb) -> {
            if (time == null) {
                return cb.conjunction();
            }
            return cb.greaterThanOrEqualTo(root.get("totalTime"), time);
        };
    }

    public static Specification<Recipe> totalTimeLessThanOrEqual(Integer time) {
        return (root, query, cb) -> {
            if (time == null) {
                return cb.conjunction();
            }
            return cb.lessThanOrEqualTo(root.get("totalTime"), time);
        };
    }

    public static Specification<Recipe> caloriesLessThanOrEqual(Double calories) {
        return (root, query, cb) -> {
            if (calories == null) {
                return cb.conjunction();
            }
            Expression<String> caloriesExpr = cb.function(
                    "jsonb_extract_path_text",
                    String.class,
                    root.get("nutrients"),
                    cb.literal("calories")
            );
            Expression<String> cleanedCalories = cb.function(
                    "replace",
                    String.class,
                    cb.function("replace", String.class, caloriesExpr, cb.literal(" kcal"), cb.literal("")),
                    cb.literal(","),
                    cb.literal("")
            );
            Expression<Double> numericCalories = cb.function(
                    "CAST",
                    Double.class,
                    cleanedCalories
            );
            return cb.lessThanOrEqualTo(numericCalories, calories);
        };
    }

    public static Specification<Recipe> caloriesGreaterThanOrEqual(Double calories) {
        return (root, query, cb) -> {
            if (calories == null) {
                return cb.conjunction();
            }

            Expression<String> caloriesExpr = cb.function(
                    "jsonb_extract_path_text",
                    String.class,
                    root.get("nutrients"),
                    cb.literal("calories")
            );

            Expression<String> cleanedCalories = cb.function(
                    "replace",
                    String.class,
                    cb.function("replace", String.class, caloriesExpr, cb.literal(" kcal"), cb.literal("")),
                    cb.literal(","),
                    cb.literal("")
            );

            Expression<Double> numericCalories = cb.function(
                    "CAST",
                    Double.class,
                    cleanedCalories
            );

            return cb.greaterThanOrEqualTo(numericCalories, calories);
        };
    }
}
