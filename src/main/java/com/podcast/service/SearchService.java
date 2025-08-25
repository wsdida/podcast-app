// backend/src/main/java/com/podcast/service/SearchService.java
package com.podcast.service;

import com.podcast.dto.*;
import com.podcast.model.User;
import org.springframework.data.domain.Pageable;

import java.util.List;

public interface SearchService {
    <T> SearchResult<T> search(String keyword, String type, Long categoryId, Pageable pageable, User user);
    List<String> getSuggestions(String keyword, User user);
    void recordSearch(String keyword, User user);
    List<TrendingSearchDto> getTrendingSearches(int limit);
    PaginationDto<SearchHistoryDto> getSearchHistory(User user, Pageable pageable);
    void clearSearchHistory(User user);
    void deleteSearchHistoryItem(User user, Long historyId);
}