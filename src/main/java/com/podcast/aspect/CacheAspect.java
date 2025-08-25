package com.podcast.aspect;

import com.alibaba.fastjson2.JSONArray;
import com.alibaba.fastjson2.JSONObject;
import org.aspectj.lang.ProceedingJoinPoint;
import org.aspectj.lang.annotation.Around;
import org.aspectj.lang.annotation.Aspect;
import org.aspectj.lang.reflect.MethodSignature;
import org.springframework.beans.factory.annotation.Autowired;

import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.scheduling.annotation.Async;
import org.springframework.stereotype.Component;

import java.lang.reflect.Method;
import java.util.concurrent.TimeUnit;

@Aspect
@Component
public class CacheAspect {

    @Autowired
    private StringRedisTemplate redisTemplate;
    
    @Autowired
    private CacheConfig cacheConfig;

    @Around("@annotation(com.podcast.aspect.Cacheable)")
    public Object cacheAround(ProceedingJoinPoint joinPoint) throws Throwable {
        MethodSignature signature = (MethodSignature) joinPoint.getSignature();
        Method method = signature.getMethod();
        Cacheable cacheable = method.getAnnotation(Cacheable.class);
        Class<?> returnType = method.getReturnType();
        // 生成缓存key
        String key = generateKey(joinPoint, cacheable.key());
        
        // 检查是否需要手动刷新缓存
        if (cacheable.allowManualRefresh() && shouldRefreshManually(joinPoint)) {
            return proceedAndCache(joinPoint, key, cacheable);
        }

        // 尝试从缓存获取数据
        String cachedValue = redisTemplate.opsForValue().get(key);
        if (cachedValue != null) {
            // 检查是否需要刷新缓存
            long ttl = redisTemplate.getExpire(key);
            RefreshStrategy strategy = determineRefreshStrategy(cacheable, ttl);
            
            switch (strategy) {
                case SYNC_REFRESH:
                    // 同步刷新
                    return proceedAndCache(joinPoint, key, cacheable);
                case ASYNC_REFRESH:
                    // 异步刷新
                    asyncRefreshCache(joinPoint, key, cacheable);
                    break;
                case NO_REFRESH:
                default:
                    // 不需要刷新，直接返回缓存值
                    break;
            }

            if (returnType.isArray()){
                return JSONArray.parseArray(cachedValue,returnType);
            }else {
                return JSONObject.parseObject(cachedValue,returnType);
            }
        }

        // 缓存未命中，执行方法并缓存结果（这会查询数据库）
        return proceedAndCache(joinPoint, key, cacheable);
    }


    /**
     * 执行方法并将结果缓存（查询数据库并缓存结果）
     */
    private Object proceedAndCache(ProceedingJoinPoint joinPoint, String key, Cacheable cacheable) throws Throwable {
        // 执行被注解的方法（通常是查询数据库）
        Object result = joinPoint.proceed();
        
        // 设置缓存过期时间
        long expireTime = cacheable.expireTime() > 0 ? cacheable.expireTime() : cacheConfig.getDefaultExpireTime();
        redisTemplate.opsForValue().set(key, JSONObject.toJSONString(result), expireTime, cacheable.timeUnit());
        
        return result;
    }

    /**
     * 异步刷新缓存
     */
    @Async
    public void asyncRefreshCache(ProceedingJoinPoint joinPoint, String key, Cacheable cacheable) {
        try {
            // 在后台执行方法并更新缓存（查询数据库）
            Object result = joinPoint.proceed();
            long expireTime = cacheable.expireTime() > 0 ? cacheable.expireTime() : cacheConfig.getDefaultExpireTime();
            redisTemplate.opsForValue().set(key, JSONObject.toJSONString(result), expireTime, cacheable.timeUnit());
        } catch (Throwable e) {
            // 异步刷新失败不应该影响主流程
            e.printStackTrace();
        }
    }

    /**
     * 生成缓存key
     */
    private String generateKey(ProceedingJoinPoint joinPoint, String keyExpression) {
        if (keyExpression != null && !keyExpression.isEmpty()) {
            // 如果指定了key表达式，使用表达式生成key
            return parseKeyExpression(keyExpression, joinPoint);
        }
        
        // 默认使用方法名+参数生成key
        StringBuilder keyBuilder = new StringBuilder();
        keyBuilder.append(joinPoint.getSignature().getDeclaringTypeName())
                  .append(".")
                  .append(joinPoint.getSignature().getName());
        
        Object[] args = joinPoint.getArgs();
        if (args.length > 0) {
            keyBuilder.append(":");
            for (int i = 0; i < args.length; i++) {
                if (i > 0) keyBuilder.append(",");
                keyBuilder.append(args[i]);
            }
        }
        
        return keyBuilder.toString();
    }

    /**
     * 解析key表达式
     */
    private String parseKeyExpression(String keyExpression, ProceedingJoinPoint joinPoint) {
        // 简单实现，实际项目中可以使用SpEL解析
        return keyExpression;
    }

    /**
     * 检查是否需要手动刷新缓存
     */
    private boolean shouldRefreshManually(ProceedingJoinPoint joinPoint) {
        // 检查方法参数中是否有刷新标记
        Object[] args = joinPoint.getArgs();
        for (Object arg : args) {
            if (arg instanceof Boolean && (Boolean) arg) {
                return true;
            }
        }
        return false;
    }

    /**
     * 确定刷新策略
     */
    private RefreshStrategy determineRefreshStrategy(Cacheable cacheable, long ttl) {
        // 获取同步刷新阈值
        long syncThreshold = cacheable.syncRefreshThreshold() >= 0 ? 
            cacheable.syncRefreshThreshold() : cacheConfig.getDefaultSyncRefreshThreshold();
            
        // 获取异步刷新阈值
        long asyncThreshold = cacheable.asyncRefreshThreshold() >= 0 ? 
            cacheable.asyncRefreshThreshold() : cacheConfig.getDefaultAsyncRefreshThreshold();
            
        // 根据TTL确定刷新策略
        if (ttl <= syncThreshold) {
            return RefreshStrategy.SYNC_REFRESH;
        } else if (ttl <= asyncThreshold) {
            return RefreshStrategy.ASYNC_REFRESH;
        } else {
            return RefreshStrategy.NO_REFRESH;
        }
    }

    /**
     * 刷新策略枚举
     */
    private enum RefreshStrategy {
        SYNC_REFRESH,   // 同步刷新
        ASYNC_REFRESH,  // 异步刷新
        NO_REFRESH      // 不刷新
    }
}
