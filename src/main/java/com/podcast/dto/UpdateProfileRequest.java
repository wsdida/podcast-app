// backend/src/main/java/com/podcast/dto/UpdateProfileRequest.java
package com.podcast.dto;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.Size;
import lombok.Data;

@Data
public class UpdateProfileRequest {
    @Size(min = 2, max = 50, message = "用户名长度必须在2-50个字符之间")
    private String username;

    @Email(message = "邮箱格式不正确")
    private String email;

    @Size(max = 200, message = "个人简介长度不能超过200个字符")
    private String bio;

    private String avatarUrl;
}