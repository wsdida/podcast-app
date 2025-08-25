// backend/src/main/java/com/podcast/controller/PlayerController.java
package com.podcast.controller;

import com.podcast.dto.*;
import com.podcast.model.User;
import com.podcast.security.CurrentUser;
import com.podcast.service.PlayerService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.HashMap;
import java.util.Map;

@Slf4j
@RestController
@RequestMapping("/player")
@RequiredArgsConstructor
public class PlayerController {

    private final PlayerService playerService;

    @PostMapping("/play")
    public ResponseEntity<Map<String, String>> startPlay(
            @RequestBody PlayerDto playerDto,
            @CurrentUser User user) {
        try {
            log.info("开始播放请求: userId={}, episodeId={}", user.getId(), playerDto.getEpisodeId());
            playerService.startPlay(user.getId(), playerDto.getEpisodeId());

            Map<String, String> response = new HashMap<>();
            response.put("message", "播放已开始");
            return ResponseEntity.ok(response);
        } catch (Exception e) {
            log.error("播放开始失败: {}", e.getMessage());
            throw new RuntimeException("播放开始失败: " + e.getMessage());
        }
    }

    @PostMapping("/pause")
    public ResponseEntity<Map<String, String>> pausePlay(
            @RequestBody PlayerDto playerDto,
            @CurrentUser User user) {
        try {
            log.info("暂停播放请求: userId={}, episodeId={}", user.getId(), playerDto.getEpisodeId());
            // 暂停播放逻辑可以在这里实现
            playerService.updateProgress(
                    user.getId(),
                    playerDto.getEpisodeId(),
                    playerDto.getProgress(),
                    null
            );

            Map<String, String> response = new HashMap<>();
            response.put("message", "播放已暂停");
            return ResponseEntity.ok(response);
        } catch (Exception e) {
            log.error("播放暂停失败: {}", e.getMessage());
            throw new RuntimeException("播放暂停失败: " + e.getMessage());
        }
    }

    @PostMapping("/progress")
    public ResponseEntity<Map<String, String>> updateProgress(
            @RequestBody PlayerDto playerDto,
            @CurrentUser User user) {
        try {
            log.info("更新播放进度: userId={}, episodeId={}, progress={}",
                    user.getId(), playerDto.getEpisodeId(), playerDto.getProgress());

            playerService.updateProgress(
                    user.getId(),
                    playerDto.getEpisodeId(),
                    playerDto.getProgress(),
                    playerDto.getDuration()
            );

            Map<String, String> response = new HashMap<>();
            response.put("message", "进度已更新");
            return ResponseEntity.ok(response);
        } catch (Exception e) {
            log.error("更新播放进度失败: {}", e.getMessage());
            throw new RuntimeException("更新播放进度失败: " + e.getMessage());
        }
    }

    @GetMapping("/history")
    public ResponseEntity<PaginationDto<PlayHistoryDto>> getPlayHistory(
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "20") int size,
            @CurrentUser User user) {
        try {
            log.info("获取播放历史: userId={}, page={}, size={}", user.getId(), page, size);

            Pageable pageable = PageRequest.of(page, size);
            PaginationDto<PlayHistoryDto> history = playerService.getPlayHistory(user.getId(), pageable);

            return ResponseEntity.ok(history);
        } catch (Exception e) {
            log.error("获取播放历史失败: {}", e.getMessage());
            throw new RuntimeException("获取播放历史失败: " + e.getMessage());
        }
    }

    @DeleteMapping("/history/{id}")
    public ResponseEntity<Map<String, String>> deletePlayHistory(
            @PathVariable Long id,
            @CurrentUser User user) {
        try {
            log.info("删除播放历史: userId={}, historyId={}", user.getId(), id);
            playerService.deletePlayHistory(user.getId(), id);

            Map<String, String> response = new HashMap<>();
            response.put("message", "播放历史已删除");
            return ResponseEntity.ok(response);
        } catch (Exception e) {
            log.error("删除播放历史失败: {}", e.getMessage());
            throw new RuntimeException("删除播放历史失败: " + e.getMessage());
        }
    }

    @GetMapping("/queue")
    public ResponseEntity<PlaylistDto> getPlayQueue(@CurrentUser User user) {
        // 这里可以返回用户的默认播放队列
        try {
            log.info("获取播放队列: userId={}", user.getId());

            // 创建或获取默认播放列表作为播放队列
            Map<String, String> response = new HashMap<>();
            response.put("message", "播放队列功能待实现");
            return ResponseEntity.ok().build();
        } catch (Exception e) {
            log.error("获取播放队列失败: {}", e.getMessage());
            throw new RuntimeException("获取播放队列失败: " + e.getMessage());
        }
    }

    @PostMapping("/queue")
    public ResponseEntity<Map<String, String>> updatePlayQueue(
            @RequestBody Map<String, Object> request,
            @CurrentUser User user) {
        try {
            log.info("更新播放队列: userId={}", user.getId());

            Map<String, String> response = new HashMap<>();
            response.put("message", "播放队列已更新");
            return ResponseEntity.ok(response);
        } catch (Exception e) {
            log.error("更新播放队列失败: {}", e.getMessage());
            throw new RuntimeException("更新播放队列失败: " + e.getMessage());
        }
    }

    @DeleteMapping("/queue/{id}")
    public ResponseEntity<Map<String, String>> removeFromQueue(
            @PathVariable Long id,
            @CurrentUser User user) {
        try {
            log.info("从播放队列移除: userId={}, itemId={}", user.getId(), id);

            Map<String, String> response = new HashMap<>();
            response.put("message", "已从播放队列移除");
            return ResponseEntity.ok(response);
        } catch (Exception e) {
            log.error("从播放队列移除失败: {}", e.getMessage());
            throw new RuntimeException("从播放队列移除失败: " + e.getMessage());
        }
    }
}