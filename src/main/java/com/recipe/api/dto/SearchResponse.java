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
public class SearchResponse<T> {

    private List<T> data;
    private int count;

    public static <T> SearchResponse<T> of(List<T> data) {
        return SearchResponse.<T>builder()
                .data(data)
                .count(data.size())
                .build();
    }
}
