package com.podcast.controller;

import com.podcast.dto.EpisodeDto;
import com.podcast.dto.PaginationDto;
import com.podcast.model.User;
import com.podcast.security.CurrentUser;
import com.podcast.service.EpisodeService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@RequestMapping("/episodes")
@RestController
@RequiredArgsConstructor
@Slf4j
public class EpisodeController {
    private final EpisodeService episodeService;
    @GetMapping("/latest")
    public ResponseEntity<PaginationDto<EpisodeDto>> getLatestEpisodes(
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "20") int size,
            @CurrentUser User user) {
        try {
            log.info("获取最新单集: page={}, size={}", page, size);

            Pageable pageable = PageRequest.of(page, size,
                    Sort.by(Sort.Direction.DESC, "publishDate"));

            PaginationDto<EpisodeDto> episodes = episodeService.getLatestEpisodes(pageable, user);
            return ResponseEntity.ok(episodes);
        } catch (Exception e) {
            log.error("获取最新单集失败: {}", e.getMessage());
            throw new RuntimeException("获取最新单集失败: " + e.getMessage());
        }

    }
}
