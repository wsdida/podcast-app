// backend/src/main/java/com/podcast/controller/SearchController.java
package com.podcast.controller;

import com.podcast.dto.*;
import com.podcast.model.User;
import com.podcast.security.CurrentUser;
import com.podcast.service.SearchService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

@Slf4j
@RestController
@RequestMapping("/search")
@RequiredArgsConstructor
public class SearchController {

    private final SearchService searchService;

    @GetMapping
    public ResponseEntity<SearchResult<Object>> search(
            @RequestParam(required = false) String q,
            @RequestParam(defaultValue = "all") String type,
            @RequestParam(required = false) Long category,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "20") int size,
            @CurrentUser User user) {
        try {
            log.info("执行搜索: q={}, type={}, category={}, page={}, size={}, userId={}",
                    q, type, category, page, size, user != null ? user.getId() : "anonymous");

            Pageable pageable = PageRequest.of(page, size, Sort.by("createdAt").descending());
            SearchResult<Object> result = searchService.search(q, type, category, pageable, user);

            return ResponseEntity.ok(result);
        } catch (Exception e) {
            log.error("搜索失败: {}", e.getMessage());
            throw new RuntimeException("搜索失败: " + e.getMessage());
        }
    }

    @GetMapping("/suggestions")
    public ResponseEntity<List<String>> getSuggestions(
            @RequestParam String q,
            @CurrentUser User user) {
        try {
            log.info("获取搜索建议: q={}, userId={}", q, user != null ? user.getId() : "anonymous");

            List<String> suggestions = searchService.getSuggestions(q, user);
            return ResponseEntity.ok(suggestions);
        } catch (Exception e) {
            log.error("获取搜索建议失败: {}", e.getMessage());
            throw new RuntimeException("获取搜索建议失败: " + e.getMessage());
        }
    }

    @GetMapping("/history")
    public ResponseEntity<PaginationDto<SearchHistoryDto>> getSearchHistory(
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "20") int size,
            @CurrentUser User user) {
        try {
            log.info("获取搜索历史: page={}, size={}, userId={}", page, size, user != null ? user.getId() : "anonymous");

            Pageable pageable = PageRequest.of(page, size);
            PaginationDto<SearchHistoryDto> history = searchService.getSearchHistory(user, pageable);

            return ResponseEntity.ok(history);
        } catch (Exception e) {
            log.error("获取搜索历史失败: {}", e.getMessage());
            throw new RuntimeException("获取搜索历史失败: " + e.getMessage());
        }
    }

    @DeleteMapping("/history")
    public ResponseEntity<Map<String, String>> clearSearchHistory(@CurrentUser User user) {
        try {
            log.info("清空搜索历史: userId={}", user != null ? user.getId() : "anonymous");

            searchService.clearSearchHistory(user);

            return ResponseEntity.ok(Map.of("message", "搜索历史已清空"));
        } catch (Exception e) {
            log.error("清空搜索历史失败: {}", e.getMessage());
            throw new RuntimeException("清空搜索历史失败: " + e.getMessage());
        }
    }

    @DeleteMapping("/history/{id}")
    public ResponseEntity<Map<String, String>> deleteSearchHistoryItem(
            @PathVariable Long id,
            @CurrentUser User user) {
        try {
            log.info("删除搜索历史项: id={}, userId={}", id, user != null ? user.getId() : "anonymous");

            searchService.deleteSearchHistoryItem(user, id);

            return ResponseEntity.ok(Map.of("message", "搜索历史项已删除"));
        } catch (Exception e) {
            log.error("删除搜索历史项失败: {}", e.getMessage());
            throw new RuntimeException("删除搜索历史项失败: " + e.getMessage());
        }
    }

    @GetMapping("/trending")
    public ResponseEntity<List<TrendingSearchDto>> getTrendingSearches(
            @RequestParam(defaultValue = "20") int limit) {
        try {
            log.info("获取热门搜索: limit={}", limit);

            List<TrendingSearchDto> trending = searchService.getTrendingSearches(limit);
            return ResponseEntity.ok(trending);
        } catch (Exception e) {
            log.error("获取热门搜索失败: {}", e.getMessage());
            throw new RuntimeException("获取热门搜索失败: " + e.getMessage());
        }
    }

}