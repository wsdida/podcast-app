package com.podcast.controller;

import com.podcast.dto.CategoryDto;
import com.podcast.dto.PaginationDto;
import com.podcast.dto.PodcastDto;
import com.podcast.model.User;
import com.podcast.security.CurrentUser;
import com.podcast.service.PodcastService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.http.ResponseEntity;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/categories")
@RequiredArgsConstructor
@Slf4j
public class CategoryController {

    private final PodcastService podcastService;

    @GetMapping
    public ResponseEntity<List<CategoryDto>> getAllCategories() {
        List<CategoryDto> categories = podcastService.getAllCategories();
        return ResponseEntity.ok(categories);
    }
    @GetMapping("/category/{categoryId}")
    @Transactional(readOnly = true)
    public ResponseEntity<PaginationDto<PodcastDto>> getPodcastsByCategory(
            @PathVariable Long categoryId,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "20") int size,
            @CurrentUser User user) {
        try {
            log.info("获取分类下播客: categoryId={}, page={}, size={}", categoryId, page, size);

            Pageable pageable = PageRequest.of(page, size, Sort.by("createdAt").descending());
            PaginationDto<PodcastDto> podcasts = podcastService.getPodcastsByCategory(categoryId, pageable, user);
            return ResponseEntity.ok(podcasts);
        } catch (Exception e) {
            log.error("获取分类下播客失败: {}", e.getMessage());
            throw new RuntimeException("获取分类下播客失败: " + e.getMessage());
        }
    }
    @GetMapping("/{id}")
    public ResponseEntity<CategoryDto> getCategory(@PathVariable Long id) {
        CategoryDto category = podcastService.getCategory(id);
        return ResponseEntity.ok(category);
    }

    @GetMapping("/{id}/podcasts")
    public ResponseEntity<PaginationDto<PodcastDto>> getPodcastsByCategory(
            @PathVariable Long id,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "20") int size,
            @RequestParam(defaultValue = "createdAt") String sortBy,
            @RequestParam(defaultValue = "desc") String sortDir) {

        Sort sort = sortDir.equalsIgnoreCase("asc") ?
                Sort.by(sortBy).ascending() : Sort.by(sortBy).descending();
        Pageable pageable = PageRequest.of(page, size, sort);

        PaginationDto<PodcastDto> podcasts = podcastService.getPodcastsByCategory(id, pageable);
        return ResponseEntity.ok(podcasts);
    }
}