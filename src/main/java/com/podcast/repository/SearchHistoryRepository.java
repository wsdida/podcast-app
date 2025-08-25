// backend/src/main/java/com/podcast/repository/SearchHistoryRepository.java
package com.podcast.repository;

import com.podcast.model.SearchHistory;
import com.podcast.model.User;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface SearchHistoryRepository extends JpaRepository<SearchHistory, Long> {
    Optional<SearchHistory> findByUserIdAndKeyword(Long userId, String keyword);

    Page<SearchHistory> findByUserIdOrderByLastSearchedDesc(Long userId, Pageable pageable);

    Page<SearchHistory> findByUserIsNullOrderByLastSearchedDesc(Pageable pageable);

    @Query("SELECT sh FROM SearchHistory sh WHERE sh.user.id = :userId AND sh.keyword LIKE %:keyword% ORDER BY sh.lastSearched DESC")
    Page<SearchHistory> findByUserIdAndKeywordContaining(Long userId, String keyword, Pageable pageable);

    @Query("SELECT sh.keyword, SUM(sh.searchCount) as total FROM SearchHistory sh GROUP BY sh.keyword ORDER BY total DESC")
    List<Object[]> findTrendingSearches();

    @Query("SELECT sh.keyword, SUM(sh.searchCount) as total FROM SearchHistory sh WHERE sh.lastSearched > :since GROUP BY sh.keyword ORDER BY total DESC")
    List<Object[]> findTrendingSearchesSince(java.time.LocalDateTime since);

    void deleteByUserId(Long userId);

    @Query("SELECT COUNT(sh) FROM SearchHistory sh WHERE sh.keyword = :keyword")
    Long countByKeyword(String keyword);
}