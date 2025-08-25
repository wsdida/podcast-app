package com.podcast.repository;

import com.podcast.model.Category;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface CategoryRepository extends JpaRepository<Category, Long> {
    Optional<Category> findBySlug(String slug);
    List<Category> findByActiveTrueOrderBySortOrder();

    @Query("SELECT c FROM Category c WHERE c.active = true AND c.parentId IS NULL")
    Page<Category> findRootCategories(Pageable pageable);

    @Query("SELECT COUNT(p) FROM Podcast p WHERE p.category.id = :categoryId AND p.active = true")
    Long countPodcastsByCategoryId(Long categoryId);

    // 添加批量查询播客数量的方法
    @Query("SELECT c.id, COUNT(p) FROM Category c LEFT JOIN Podcast p ON c.id = p.category.id AND p.active = true WHERE c.id IN :categoryIds GROUP BY c.id")
    List<Object[]> countPodcastsByCategoryIds(List<Long> categoryIds);

    // 添加缺失的方法
    List<Category> findAllByActiveTrue();

    // 或者更明确的方法名
    @Query("SELECT c FROM Category c WHERE c.active = true ORDER BY c.sortOrder")
    List<Category> findAllActive();
}