package com.recipe.api.repository;

import com.recipe.api.Model.Recipe;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface RecipeRepository extends JpaRepository<Recipe, Long>, JpaSpecificationExecutor<Recipe> {

    Page<Recipe> findByCuisineIgnoreCase(String cuisine, Pageable pageable);
    Page<Recipe> findByTitleContainingIgnoreCase(String title, Pageable pageable);
    Page<Recipe> findByRatingGreaterThanEqual(Double rating, Pageable pageable);
    @Query(value = "SELECT * FROM recipes WHERE " +
            "CAST(REPLACE(REPLACE(nutrients->>'calories', ' kcal', ''), ',', '') AS DECIMAL) <= :maxCalories",
            nativeQuery = true)
    List<Recipe> findByCaloriesLessThanEqual(@Param("maxCalories") Double maxCalories);
    @Query(value = "SELECT r FROM Recipe r WHERE " +
            "(:title IS NULL OR LOWER(r.title) LIKE LOWER(CONCAT('%', :title, '%'))) AND " +
            "(:cuisine IS NULL OR LOWER(r.cuisine) = LOWER(:cuisine)) AND " +
            "(:minRating IS NULL OR r.rating >= :minRating) AND " +
            "(:maxRating IS NULL OR r.rating <= :maxRating) AND " +
            "(:minTime IS NULL OR r.totalTime >= :minTime) AND " +
            "(:maxTime IS NULL OR r.totalTime <= :maxTime)")
    Page<Recipe> searchRecipes(
            @Param("title") String title,
            @Param("cuisine") String cuisine,
            @Param("minRating") Double minRating,
            @Param("maxRating") Double maxRating,
            @Param("minTime") Integer minTime,
            @Param("maxTime") Integer maxTime,
            Pageable pageable
    );
}
