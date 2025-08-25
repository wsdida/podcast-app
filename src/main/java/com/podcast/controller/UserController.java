// backend/src/main/java/com/podcast/controller/UserController.java
package com.podcast.controller;

import com.podcast.dto.*;
import com.podcast.model.User;
import com.podcast.security.CurrentUser;
import com.podcast.service.UserService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import jakarta.validation.Valid;
import java.util.HashMap;
import java.util.Map;

@Slf4j
@RestController
@RequestMapping("/users")
@RequiredArgsConstructor
public class UserController {

    private final UserService userService;

    @GetMapping("/profile")
    public ResponseEntity<UserDto> getCurrentUserProfile(@CurrentUser User user) {
        try {
            log.info("获取当前用户资料: userId={}", user.getId());
            UserDto userProfile = userService.getUserProfile(user.getId());
            return ResponseEntity.ok(userProfile);
        } catch (Exception e) {
            log.error("获取用户资料失败: {}", e.getMessage());
            throw new RuntimeException("获取用户资料失败: " + e.getMessage());
        }
    }

    @PutMapping("/profile")
    public ResponseEntity<UserDto> updateProfile(
            @Valid @RequestBody UpdateProfileRequest request,
            @CurrentUser User user) {
        try {
            log.info("更新用户资料: userId={}", user.getId());
            UserDto updatedProfile = userService.updateProfile(user.getId(), request);
            return ResponseEntity.ok(updatedProfile);
        } catch (Exception e) {
            log.error("更新用户资料失败: {}", e.getMessage());
            throw new RuntimeException("更新用户资料失败: " + e.getMessage());
        }
    }

    @PostMapping("/avatar")
    public ResponseEntity<UserDto> uploadAvatar(
            @RequestParam("file") MultipartFile file,
            @CurrentUser User user) {
        try {
            log.info("上传用户头像: userId={}", user.getId());
            UserDto updatedProfile = userService.uploadAvatar(user.getId(), file);
            return ResponseEntity.ok(updatedProfile);
        } catch (Exception e) {
            log.error("上传头像失败: {}", e.getMessage());
            throw new RuntimeException("上传头像失败: " + e.getMessage());
        }
    }

    @GetMapping("/stats")
    public ResponseEntity<UserStatsDto> getUserStats(@CurrentUser User user) {
        try {
            log.info("获取用户统计: userId={}", user.getId());
            UserStatsDto stats = userService.getUserStats(user.getId());
            return ResponseEntity.ok(stats);
        } catch (Exception e) {
            log.error("获取用户统计失败: {}", e.getMessage());
            throw new RuntimeException("获取用户统计失败: " + e.getMessage());
        }
    }

    @DeleteMapping("/account")
    public ResponseEntity<Map<String, String>> deleteAccount(
            @CurrentUser User user) {
        try {
            log.info("删除用户账户: userId={}", user.getId());
            userService.deleteAccount(user.getId());

            Map<String, String> response = new HashMap<>();
            response.put("message", "账户删除成功");
            return ResponseEntity.ok(response);
        } catch (Exception e) {
            log.error("删除账户失败: {}", e.getMessage());
            throw new RuntimeException("删除账户失败: " + e.getMessage());
        }
    }
}