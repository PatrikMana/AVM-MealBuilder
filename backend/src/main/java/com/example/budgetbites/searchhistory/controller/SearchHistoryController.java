package com.example.budgetbites.searchhistory.controller;

import com.example.budgetbites.searchhistory.dto.request.SearchTermRequest;
import com.example.budgetbites.searchhistory.dto.response.SearchHistoryResponse;
import com.example.budgetbites.searchhistory.service.SearchHistoryService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

import jakarta.validation.Valid;
import org.springframework.web.server.ResponseStatusException;
import java.util.List;

@RestController
@RequestMapping({"/search-history"})
@Validated
public class SearchHistoryController {

    private static final Logger logger = LoggerFactory.getLogger(SearchHistoryController.class);

    @Autowired
    private SearchHistoryService searchHistoryService;

    @PostMapping
    public ResponseEntity<SearchHistoryResponse> addSearch(@Valid @RequestBody SearchTermRequest request) {
        logger.info("POST /search-history called with payload: userId={}, searchedTerm={}, type={}, glass={}, category={}, price={}",
                request.getUserId(), request.getSearchedTerm(), request.getType(), request.getGlass(), request.getCategory(), request.getPrice());
        try {
            SearchHistoryResponse resp = searchHistoryService.addSearchTerm(
                    request.getUserId(),
                    request.getSearchedTerm(),
                    request.getType(),
                    request.getGlass(),
                    request.getCategory(),
                    request.getPrice()
            );
            return ResponseEntity.ok(resp);
        } catch (ResponseStatusException rse) {
            logger.warn("Handled error while saving search history for userId={}: {}", request.getUserId(), rse.getReason(), rse);
            throw rse;
        } catch (Exception ex) {
            logger.error("Unexpected error while handling POST /search-history for userId={}: {}", request.getUserId(), ex.getMessage(), ex);
            throw new ResponseStatusException(org.springframework.http.HttpStatus.INTERNAL_SERVER_ERROR, "Internal server error");
        }
    }

    @GetMapping("/{userId}")
    public ResponseEntity<List<SearchHistoryResponse>> getHistory(@PathVariable Long userId) {
        logger.info("GET /search-history/{} called", userId);
        try {
            List<SearchHistoryResponse> history = searchHistoryService.getHistoryForUser(userId);
            return ResponseEntity.ok(history);
        } catch (ResponseStatusException rse) {
            logger.warn("Handled error while fetching history for userId={}: {}", userId, rse.getReason(), rse);
            throw rse;
        } catch (Exception ex) {
            logger.error("Unexpected error while handling GET /search-history/{}: {}", userId, ex.getMessage(), ex);
            throw new ResponseStatusException(org.springframework.http.HttpStatus.INTERNAL_SERVER_ERROR, "Internal server error");
        }
    }
}
