// backend/src/main/java/com/podcast/controller/PlaylistController.java
package com.podcast.controller;

import com.podcast.dto.*;
import com.podcast.model.User;
import com.podcast.security.CurrentUser;
import com.podcast.service.PlaylistService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import jakarta.validation.Valid;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

@Slf4j
@RestController
@RequestMapping("/playlists")
@RequiredArgsConstructor
public class PlaylistController {

    private final PlaylistService playlistService;

    @GetMapping
    public ResponseEntity<PaginationDto<PlaylistDto>> getUserPlaylists(
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "20") int size,
            @CurrentUser User user) {
        try {
            log.info("获取用户播放列表: userId={}, page={}, size={}", user.getId(), page, size);

            Pageable pageable = PageRequest.of(page, size);
            PaginationDto<PlaylistDto> playlists = playlistService.getUserPlaylists(user, pageable);
            return ResponseEntity.ok(playlists);
        } catch (Exception e) {
            log.error("获取播放列表失败: {}", e.getMessage());
            throw new RuntimeException("获取播放列表失败: " + e.getMessage());
        }
    }

    @PostMapping
    public ResponseEntity<PlaylistDto> createPlaylist(
            @Valid @RequestBody PlaylistCreateRequest request,
            @CurrentUser User user) {
        try {
            log.info("创建播放列表: userId={}, name={}", user.getId(), request.getName());

            PlaylistDto playlist = playlistService.createPlaylist(user, request);
            return ResponseEntity.ok(playlist);
        } catch (Exception e) {
            log.error("创建播放列表失败: {}", e.getMessage());
            throw new RuntimeException("创建播放列表失败: " + e.getMessage());
        }
    }

    @GetMapping("/{id}")
    public ResponseEntity<PlaylistDto> getPlaylist(
            @PathVariable Long id,
            @CurrentUser User user) {
        try {
            log.info("获取播放列表详情: userId={}, playlistId={}", user.getId(), id);

            PlaylistDto playlist = playlistService.getPlaylist(user, id);
            return ResponseEntity.ok(playlist);
        } catch (Exception e) {
            log.error("获取播放列表详情失败: {}", e.getMessage());
            throw new RuntimeException("获取播放列表详情失败: " + e.getMessage());
        }
    }

    @PutMapping("/{id}")
    public ResponseEntity<PlaylistDto> updatePlaylist(
            @PathVariable Long id,
            @Valid @RequestBody PlaylistUpdateRequest request,
            @CurrentUser User user) {
        try {
            log.info("更新播放列表: userId={}, playlistId={}", user.getId(), id);

            PlaylistDto playlist = playlistService.updatePlaylist(user, id, request);
            return ResponseEntity.ok(playlist);
        } catch (Exception e) {
            log.error("更新播放列表失败: {}", e.getMessage());
            throw new RuntimeException("更新播放列表失败: " + e.getMessage());
        }
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Map<String, String>> deletePlaylist(
            @PathVariable Long id,
            @CurrentUser User user) {
        try {
            log.info("删除播放列表: userId={}, playlistId={}", user.getId(), id);

            playlistService.deletePlaylist(user, id);

            Map<String, String> response = new HashMap<>();
            response.put("message", "播放列表删除成功");
            return ResponseEntity.ok(response);
        } catch (Exception e) {
            log.error("删除播放列表失败: {}", e.getMessage());
            throw new RuntimeException("删除播放列表失败: " + e.getMessage());
        }
    }

    @PostMapping("/{id}/episodes")
    public ResponseEntity<PlaylistItemDto> addEpisode(
            @PathVariable Long id,
            @Valid @RequestBody AddEpisodeRequest request,
            @CurrentUser User user) {
        try {
            log.info("添加单集到播放列表: userId={}, playlistId={}, episodeId={}",
                    user.getId(), id, request.getEpisodeId());

            PlaylistItemDto item = playlistService.addEpisode(user, id, request.getEpisodeId());
            return ResponseEntity.ok(item);
        } catch (Exception e) {
            log.error("添加单集失败: {}", e.getMessage());
            throw new RuntimeException("添加单集失败: " + e.getMessage());
        }
    }

    @DeleteMapping("/{id}/episodes/{episodeId}")
    public ResponseEntity<Map<String, String>> removeEpisode(
            @PathVariable Long id,
            @PathVariable Long episodeId,
            @CurrentUser User user) {
        try {
            log.info("从播放列表移除单集: userId={}, playlistId={}, episodeId={}",
                    user.getId(), id, episodeId);

            playlistService.removeEpisode(user, id, episodeId);

            Map<String, String> response = new HashMap<>();
            response.put("message", "单集移除成功");
            return ResponseEntity.ok(response);
        } catch (Exception e) {
            log.error("移除单集失败: {}", e.getMessage());
            throw new RuntimeException("移除单集失败: " + e.getMessage());
        }
    }

    @GetMapping("/user/{userId}")
    public ResponseEntity<List<PlaylistDto>> getUserPublicPlaylists(@PathVariable Long userId) {
        try {
            log.info("获取用户公开播放列表: userId={}", userId);

            List<PlaylistDto> playlists = playlistService.getUserPublicPlaylists(userId);
            return ResponseEntity.ok(playlists);
        } catch (Exception e) {
            log.error("获取用户公开播放列表失败: {}", e.getMessage());
            throw new RuntimeException("获取用户公开播放列表失败: " + e.getMessage());
        }
    }
}