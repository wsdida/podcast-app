package com.podcast.service;


import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.stereotype.Service;
import java.util.concurrent.TimeUnit;

@Service
public class RedisRefreshTokenService {

    @Autowired
    private StringRedisTemplate stringRedisTemplate;

    private static final String REFRESH_TOKEN_PREFIX = "refresh_token:";
    private static final String USER_REFRESH_TOKEN_PREFIX = "user_refresh_token:";

    /**
     * 保存刷新token到Redis
     * @param username 用户名
     * @param refreshToken 刷新token
     * @param expiration 过期时间（毫秒）
     */
    public void saveRefreshToken(String username, String refreshToken, Long expiration) {
        // 先删除该用户已存在的刷新token
        removeRefreshToken(username);

        // 保存新的刷新token
        String userTokenKey = REFRESH_TOKEN_PREFIX + username;
        String tokenUserKey = USER_REFRESH_TOKEN_PREFIX + refreshToken;

        stringRedisTemplate.opsForValue().set(userTokenKey, refreshToken, expiration, TimeUnit.MILLISECONDS);
        stringRedisTemplate.opsForValue().set(tokenUserKey, username, expiration, TimeUnit.MILLISECONDS);
    }

    /**
     * 根据用户名获取刷新token
     * @param username 用户名
     * @return 刷新token
     */
    public String getRefreshTokenByUsername(String username) {
        String key = REFRESH_TOKEN_PREFIX + username;
        return stringRedisTemplate.opsForValue().get(key);
    }

    /**
     * 根据刷新token获取用户名
     * @param refreshToken 刷新token
     * @return 用户名
     */
    public String getUsernameByRefreshToken(String refreshToken) {
        String key = USER_REFRESH_TOKEN_PREFIX + refreshToken;
        return stringRedisTemplate.opsForValue().get(key);
    }

    /**
     * 验证刷新token是否有效
     * @param username 用户名
     * @param refreshToken 刷新token
     * @return 是否有效
     */
    public boolean validateRefreshToken(String username, String refreshToken) {
        String storedToken = getRefreshTokenByUsername(username);
        return storedToken != null && storedToken.equals(refreshToken);
    }

    /**
     * 删除用户的刷新token
     * @param username 用户名
     */
    public void removeRefreshToken(String username) {
        String refreshToken = getRefreshTokenByUsername(username);
        if (refreshToken != null) {
            String userTokenKey = REFRESH_TOKEN_PREFIX + username;
            String tokenUserKey = USER_REFRESH_TOKEN_PREFIX + refreshToken;

            stringRedisTemplate.delete(userTokenKey);
            stringRedisTemplate.delete(tokenUserKey);
        }
    }

    /**
     * 根据刷新token删除
     * @param refreshToken 刷新token
     */
    public void removeRefreshTokenByToken(String refreshToken) {
        String username = getUsernameByRefreshToken(refreshToken);
        if (username != null) {
            String userTokenKey = REFRESH_TOKEN_PREFIX + username;
            String tokenUserKey = USER_REFRESH_TOKEN_PREFIX + refreshToken;

            stringRedisTemplate.delete(userTokenKey);
            stringRedisTemplate.delete(tokenUserKey);
        }
    }
}
