package com.podcast.service.impl;


import com.podcast.dto.AuthResponse;
import com.podcast.dto.LoginRequest;
import com.podcast.dto.RegisterRequest;
import com.podcast.dto.UserDto;
import com.podcast.model.User;
import com.podcast.repository.UserRepository;
import com.podcast.security.JwtUtil;
import com.podcast.service.AuthService;
import com.podcast.service.RedisRefreshTokenService;
import lombok.RequiredArgsConstructor;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
public class AuthServiceImpl implements AuthService {

    private final UserRepository userRepository;
    private final AuthenticationManager authenticationManager;
    private final UserDetailsService userDetailsService;
    private final JwtUtil jwtUtil;
    private final RedisRefreshTokenService redisRefreshTokenService;
    private final PasswordEncoder passwordEncoder;

    @Override
    public AuthResponse register(RegisterRequest request) {
        // 检查邮箱和用户名是否已存在
        if (userRepository.existsByEmail(request.getEmail())) {
            throw new RuntimeException("邮箱已被注册");
        }

        if (userRepository.existsByUsername(request.getUsername())) {
            throw new RuntimeException("用户名已被使用");
        }

        // 创建用户
        User user = User.builder()
                .username(request.getUsername())
                .email(request.getEmail())
                .active(true)
                .emailVerified(true)
                .passwordHash(passwordEncoder.encode(request.getPassword()))
                .build();

        User savedUser = userRepository.save(user);

        // 生成JWT token
        UserDetails userDetails = userDetailsService.loadUserByUsername(savedUser.getEmail());
        String token = jwtUtil.generateToken(userDetails);
        String refreshToken = jwtUtil.generateRefreshToken(userDetails);

        return AuthResponse.builder()
                .token(token)
                .refreshToken(refreshToken)
                .user(convertToDto(savedUser))
                .expiresIn(86400L) // 24小时
                .build();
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
                .createdAt(user.getCreatedAt())
                .build();
    }
    @Override
    public AuthResponse login(LoginRequest request) {
        // 验证用户凭据
        authenticationManager.authenticate(
                new UsernamePasswordAuthenticationToken(request.getEmail(), request.getPassword())
        );

        // 加载用户详情
        UserDetails userDetails = userDetailsService.loadUserByUsername(request.getEmail());
        
        // 获取用户对象
        User user = userRepository.findByEmail(request.getEmail())
                .orElseThrow(() -> new RuntimeException("用户不存在"));
        UsernamePasswordAuthenticationToken authToken = 
                new UsernamePasswordAuthenticationToken(user, null, userDetails.getAuthorities());
        SecurityContextHolder.getContext().setAuthentication(authToken);

        // 生成token
        String accessToken = jwtUtil.generateToken(userDetails);

        String refreshToken =  jwtUtil.generateRefreshToken(userDetails);

        // 保存刷新token到Redis
        redisRefreshTokenService.saveRefreshToken(
                userDetails.getUsername(),
                refreshToken,
                jwtUtil.getExpirationTimeRemaining(refreshToken)
        );

        return AuthResponse.builder()
                .token(accessToken)
                .refreshToken(refreshToken).
                expiresIn(jwtUtil.getExpirationTimeRemaining(accessToken)).
                build();
    }

    public AuthResponse refreshToken(String refreshTokenStr) {
        // 验证刷新token格式
        if (refreshTokenStr == null || refreshTokenStr.isEmpty()) {
            throw new RuntimeException("Refresh token is required");
        }

        // 通过刷新token获取用户名
        String username = redisRefreshTokenService.getUsernameByRefreshToken(refreshTokenStr);
        if (username == null) {
            throw new RuntimeException("Invalid refresh token");
        }

        // 验证刷新token是否有效
        if (!redisRefreshTokenService.validateRefreshToken(username, refreshTokenStr)) {
            throw new RuntimeException("Invalid refresh token");
        }

        // 加载用户详情
        UserDetails userDetails = userDetailsService.loadUserByUsername(username);
        
        // 获取用户对象
        User user = userRepository.findByEmail(username)
                .orElseThrow(() -> new RuntimeException("用户不存在"));
        UsernamePasswordAuthenticationToken authToken =
                new UsernamePasswordAuthenticationToken(user, null, userDetails.getAuthorities());
        SecurityContextHolder.getContext().setAuthentication(authToken);

        // 生成新的访问token
        String newAccessToken = jwtUtil.generateToken(userDetails);

        // 生成新的刷新token
        String newRefreshToken = jwtUtil.generateRefreshToken(userDetails);

        // 更新Redis中的刷新token
        redisRefreshTokenService.saveRefreshToken(
                username,
                newRefreshToken,
                jwtUtil.getExpirationTimeRemaining(newRefreshToken)
        );

        return AuthResponse.builder().
                token(newAccessToken).
                refreshToken(newRefreshToken).expiresIn(jwtUtil.getExpirationTimeRemaining(newAccessToken)).build();
    }

    public void logout(String token) {
        try {
            // 清除SecurityContext中的认证信息
            SecurityContextHolder.clearContext();
            
            // 从访问token中提取用户名
            String username = jwtUtil.getUsernameFromToken(token);

            // 删除用户的刷新token
            redisRefreshTokenService.removeRefreshToken(username);
        } catch (Exception e) {
            // 如果token无效，忽略错误
        }
    }
}
