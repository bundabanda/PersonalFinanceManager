package com.personalfinancemanager.model;

import com.fasterxml.jackson.annotation.JsonCreator;
import com.fasterxml.jackson.annotation.JsonProperty;

// бюджет - лимит трат по конкретной категории

public class Budget {
    @JsonProperty("categoryName")
    private final String categoryName;
    @JsonProperty("limit")
    private final double limit;

    @JsonCreator
    public Budget(@JsonProperty("categoryName") String categoryName,
                  @JsonProperty("limit") double limit) {
        this.categoryName = categoryName;
        this.limit = limit;
    }

    public String getCategoryName() {
        return categoryName;
    }

    public double getLimit() {
        return limit;
    }
}
