// backend/src/main/java/com/podcast/service/UserService.java
package com.podcast.service;

import com.podcast.dto.UpdateProfileRequest;
import com.podcast.dto.UserDto;
import com.podcast.dto.UserStatsDto;
import com.podcast.model.User;
import org.springframework.web.multipart.MultipartFile;

import java.util.Optional;

public interface UserService {
    UserDto getUserProfile(Long userId);
    UserDto updateProfile(Long userId, UpdateProfileRequest request);
    UserDto uploadAvatar(Long userId, MultipartFile file);
    UserStatsDto getUserStats(Long userId);
    void deleteAccount(Long userId);
    User findByEmailOrUsername(String username,String email);
}