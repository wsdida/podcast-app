// backend/src/main/java/com/podcast/service/impl/UserServiceImpl.java
package com.podcast.service.impl;

import com.podcast.aspect.Cacheable;
import com.podcast.dto.UpdateProfileRequest;
import com.podcast.dto.UserDto;
import com.podcast.dto.UserStatsDto;
import com.podcast.model.User;
import com.podcast.repository.*;
import com.podcast.service.UserService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.time.LocalDateTime;
import java.util.Optional;
import java.util.UUID;

@Slf4j
@Service
@RequiredArgsConstructor
@Transactional
public class UserServiceImpl implements UserService {

    private final UserRepository userRepository;
    private final PodcastRepository podcastRepository;
    private final EpisodeRepository episodeRepository;
    private final FavoriteRepository favoriteRepository;
    private final PlaylistRepository playlistRepository;
    private final SubscriptionRepository subscriptionRepository;
    private final PlayHistoryRepository playHistoryRepository;

    @Override
    @Transactional(readOnly = true)
    public UserDto getUserProfile(Long userId) {
        log.info("获取用户资料: userId={}", userId);

        User user = userRepository.findById(userId)
                .orElseThrow(() -> new RuntimeException("用户不存在"));

        return convertToDto(user);
    }

    @Override
    public UserDto updateProfile(Long userId, UpdateProfileRequest request) {
        log.info("更新用户资料: userId={}", userId);

        User user = userRepository.findById(userId)
                .orElseThrow(() -> new RuntimeException("用户不存在"));

        if (request.getUsername() != null) {
            user.setUsername(request.getUsername());
        }
        if (request.getEmail() != null) {
            user.setEmail(request.getEmail());
        }
        if (request.getBio() != null) {
            user.setBio(request.getBio());
        }
        if (request.getAvatarUrl() != null) {
            user.setAvatarUrl(request.getAvatarUrl());
        }

        User updatedUser = userRepository.save(user);
        log.info("用户资料更新成功: userId={}", userId);

        return convertToDto(updatedUser);
    }

    @Override
    public UserDto uploadAvatar(Long userId, MultipartFile file) {
        log.info("上传用户头像: userId={}", userId);

        if (file.isEmpty()) {
            throw new RuntimeException("请选择要上传的文件");
        }

        try {
            // 生成唯一文件名
            String originalFilename = file.getOriginalFilename();
            String extension = "";
            if (originalFilename != null && originalFilename.contains(".")) {
                extension = originalFilename.substring(originalFilename.lastIndexOf("."));
            }
            String filename = "avatar_" + userId + "_" + UUID.randomUUID() + extension;

            // 保存文件到服务器
            Path uploadPath = Paths.get("uploads/avatars");
            if (!Files.exists(uploadPath)) {
                Files.createDirectories(uploadPath);
            }

            Path filePath = uploadPath.resolve(filename);
            file.transferTo(filePath);

            // 更新用户头像URL
            User user = userRepository.findById(userId)
                    .orElseThrow(() -> new RuntimeException("用户不存在"));

            String avatarUrl = "/uploads/avatars/" + filename;
            user.setAvatarUrl(avatarUrl);
            User updatedUser = userRepository.save(user);

            log.info("头像上传成功: userId={}, filename={}", userId, filename);

            return convertToDto(updatedUser);
        } catch (IOException e) {
            log.error("上传头像失败: userId={}, error={}", userId, e.getMessage());
            throw new RuntimeException("上传头像失败: " + e.getMessage());
        }
    }

    @Override
    @Transactional(readOnly = true)
    public UserStatsDto getUserStats(Long userId) {
        log.info("获取用户统计: userId={}", userId);

        Long podcastCount = subscriptionRepository.countByUserId(userId);
        Long favoriteCount = favoriteRepository.countByUserId(userId);
        Long playlistCount = playlistRepository.countByUserId(userId);
        Long subscriptionCount = subscriptionRepository.countByUserId(userId);

        // 计算收听时间
        Long listeningTime = playHistoryRepository.findByUserId(userId).stream()
                .mapToLong(history -> history.getDuration() != null ? history.getDuration() : 0)
                .sum();

        // 计算听过的单集数
        Long episodeCount = playHistoryRepository.countByUserId(userId);

        return UserStatsDto.builder()
                .userId(userId)
                .podcastCount(podcastCount)
                .episodeCount(episodeCount)
                .favoriteCount(favoriteCount)
                .playlistCount(playlistCount)
                .listeningTime(listeningTime)
                .subscriptionCount(subscriptionCount)
                .build();
    }

    @Override
    public void deleteAccount(Long userId) {
        log.info("删除用户账户: userId={}", userId);

        User user = userRepository.findById(userId)
                .orElseThrow(() -> new RuntimeException("用户不存在"));

        // 删除相关数据
        // 注意：实际项目中需要更谨慎地处理数据删除策略
        subscriptionRepository.deleteByUserId(userId);
        favoriteRepository.deleteByUserId(userId);
        playlistRepository.deleteByUserId(userId);
        playHistoryRepository.deleteByUserId(userId);

        // 标记用户为已删除而不是物理删除
        user.setActive(false);
       // user.setDeletedAt(LocalDateTime.now());
        userRepository.save(user);

        log.info("用户账户删除成功: userId={}", userId);
    }

    @Override
    @Cacheable
    public User findByEmailOrUsername(String username, String email) {
        return userRepository.findByEmailOrUsername(username, email).get();
    }

    private UserDto convertToDto(User user) {
        return UserDto.builder()
                .id(user.getId())
                .username(user.getUsername())
                .email(user.getEmail())
                .avatarUrl(user.getAvatarUrl())
                .bio(user.getBio())
                .memberLevel(user.getMemberLevel())
                .emailVerified(user.getEmailVerified())
                .active(user.getActive())
                .createdAt(user.getCreatedAt())
                .updatedAt(user.getUpdatedAt())
                .build();
    }
}