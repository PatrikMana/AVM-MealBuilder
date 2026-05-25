package com.example.budgetbites.searchhistory.service;

import com.example.budgetbites.searchhistory.dto.response.SearchHistoryResponse;
import com.example.budgetbites.searchhistory.entity.SearchHistory;
import com.example.budgetbites.searchhistory.repository.SearchHistoryRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.dao.DataAccessException;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;

import java.util.List;
import java.util.stream.Collectors;

@Service
public class SearchHistoryService {

    private static final Logger logger = LoggerFactory.getLogger(SearchHistoryService.class);

    @Autowired
    private SearchHistoryRepository searchHistoryRepository;

    public SearchHistoryResponse addSearchTerm(Long userId, String searchedTerm, String type, String glass, String category, Integer price) {
        if (userId == null) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "userId nesmí být null");
        }

        SearchHistory sh = new SearchHistory(userId, searchedTerm, type, glass, category, price);
        try {
            sh = searchHistoryRepository.save(sh);
        } catch (DataAccessException dae) {
            logger.error("Database error while saving search history for userId={}: {}", userId, dae.getMessage(), dae);
            throw new ResponseStatusException(HttpStatus.INTERNAL_SERVER_ERROR, "Database error: " + dae.getMostSpecificCause().getMessage());
        } catch (Exception ex) {
            logger.error("Unexpected error while saving search history for userId={}: {}", userId, ex.getMessage(), ex);
            throw new ResponseStatusException(HttpStatus.INTERNAL_SERVER_ERROR, "Unexpected error: " + ex.getMessage());
        }

        return new SearchHistoryResponse(sh.getId(), sh.getUserId(), sh.getSearchedTerm(), sh.getType(), sh.getGlass(), sh.getCategory(), sh.getPrice());
    }

    public List<SearchHistoryResponse> getHistoryForUser(Long userId) {
        if (userId == null) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "userId nesmí být null");
        }

        List<SearchHistoryResponse> results;
        try {
            results = searchHistoryRepository.findByUserIdOrderByIdDesc(userId).stream()
                    .map(s -> new SearchHistoryResponse(s.getId(), s.getUserId(), s.getSearchedTerm(), s.getType(), s.getGlass(), s.getCategory(), s.getPrice()))
                    .collect(Collectors.toList());
        } catch (DataAccessException dae) {
            logger.error("Database error while fetching search history for userId={}: {}", userId, dae.getMessage(), dae);
            throw new ResponseStatusException(HttpStatus.INTERNAL_SERVER_ERROR, "Database error: " + dae.getMostSpecificCause().getMessage());
        } catch (Exception ex) {
            logger.error("Unexpected error while fetching search history for userId={}: {}", userId, ex.getMessage(), ex);
            throw new ResponseStatusException(HttpStatus.INTERNAL_SERVER_ERROR, "Unexpected error: " + ex.getMessage());
        }

        return results;
    }
}
