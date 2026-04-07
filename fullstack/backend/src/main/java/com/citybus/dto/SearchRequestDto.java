package com.citybus.dto;

import jakarta.validation.constraints.NotBlank;

public class SearchRequestDto {
    @NotBlank
    private String query;

    public String getQuery() {
        return query;
    }

    public void setQuery(String query) {
        this.query = query;
    }
}
