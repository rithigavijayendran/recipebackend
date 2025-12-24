package com.recipe.api.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import java.util.List;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class PaginatedResponse<T> {
    private List<T> data;
    private int count;
    private int currentPage;
    private int pageSize;
    private long totalItems;
    private int totalPages;
    public static <T> PaginatedResponse<T> of(int page, int limit, long totalItems, List<T> data) {
        int totalPages = (int) Math.ceil((double) totalItems / limit);
        return PaginatedResponse.<T>builder()
                .data(data)
                .count(data.size())
                .currentPage(page)
                .pageSize(limit)
                .totalItems(totalItems)
                .totalPages(totalPages)
                .build();
    }
}
