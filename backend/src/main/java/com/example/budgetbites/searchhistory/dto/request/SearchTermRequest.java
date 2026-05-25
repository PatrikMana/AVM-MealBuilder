package com.example.budgetbites.searchhistory.dto.request;

import jakarta.validation.constraints.NotNull;

public class SearchTermRequest {
    @NotNull
    private Long userId;

    private String searchedTerm;
    private String type;
    private String glass;
    private String category;
    private Integer price;

    public SearchTermRequest() {}

    public SearchTermRequest(Long userId, String searchedTerm, String type, String glass, String category, Integer price) {
        this.userId = userId;
        this.searchedTerm = searchedTerm;
        this.type = type;
        this.glass = glass;
        this.category = category;
        this.price = price;
    }

    public Long getUserId() {
        return userId;
    }

    public void setUserId(Long userId) {
        this.userId = userId;
    }

    public String getSearchedTerm() {
        return searchedTerm;
    }

    public void setSearchedTerm(String searchedTerm) {
        this.searchedTerm = searchedTerm;
    }

    public String getType() {
        return type;
    }

    public void setType(String type) {
        this.type = type;
    }

    public String getGlass() {
        return glass;
    }

    public void setGlass(String glass) {
        this.glass = glass;
    }

    public String getCategory() {
        return category;
    }

    public void setCategory(String category) {
        this.category = category;
    }

    public Integer getPrice() {
        return price;
    }

    public void setPrice(Integer price) {
        this.price = price;
    }
}
