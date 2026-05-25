package com.example.budgetbites.searchhistory.entity;

import jakarta.persistence.*;

@Entity
@Table(name = "search_history")
public class SearchHistory {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "user_id", nullable = false)
    private Long userId;

    @Column(name = "searched_term")
    private String searchedTerm;

    @Column(name = "type")
    private String type;

    @Column(name = "glass")
    private String glass;

    @Column(name = "category")
    private String category;

    @Column(name = "price")
    private Integer price;

    public SearchHistory() {}

    public SearchHistory(Long userId, String searchedTerm, String type, String glass, String category, Integer price) {
        this.userId = userId;
        this.searchedTerm = searchedTerm;
        this.type = type;
        this.glass = glass;
        this.category = category;
        this.price = price;
    }

    public Long getId() {
        return id;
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
