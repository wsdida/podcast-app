package com.podcast.aspect;

import com.fasterxml.jackson.annotation.JsonAutoDetect;
import com.fasterxml.jackson.annotation.PropertyAccessor;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.databind.jsontype.impl.LaissezFaireSubTypeValidator;
import com.fasterxml.jackson.datatype.jsr310.JavaTimeModule;
import lombok.Data;
import lombok.Getter;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.data.redis.connection.RedisConnectionFactory;
import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.data.redis.serializer.Jackson2JsonRedisSerializer;
import org.springframework.data.redis.serializer.StringRedisSerializer;
import org.springframework.scheduling.annotation.EnableAsync;

@Configuration
@EnableAsync
@Data
public class CacheConfig {

    @Value("${spring.cache.redis.default-expire-time:3600}")
    private long defaultExpireTime;

    /**
     * -- GETTER --
     *  获取默认的同步刷新时间阈值
     *
     * @return 同步刷新时间阈值（秒）
     */
    @Getter
    @Value("${spring.cache.redis.sync-refresh-threshold:600}")
    private long defaultSyncRefreshThreshold;

    /**
     * -- GETTER --
     *  获取默认的异步刷新时间阈值
     *
     * @return 异步刷新时间阈值（秒）
     */
    @Getter
    @Value("${spring.cache.redis.async-refresh-threshold:1800}")
    private long defaultAsyncRefreshThreshold;


    
    @Bean
    public StringRedisTemplate stringRedisTemplate(RedisConnectionFactory redisConnectionFactory) {
        StringRedisTemplate template = new StringRedisTemplate();
        template.setConnectionFactory(redisConnectionFactory);
        template.setKeySerializer(new StringRedisSerializer());
        template.setValueSerializer(new StringRedisSerializer());
        template.setHashKeySerializer(new StringRedisSerializer());
        template.setHashValueSerializer(new StringRedisSerializer());
        template.afterPropertiesSet();
        return template;
    }


}
