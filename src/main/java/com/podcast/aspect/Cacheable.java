package com.podcast.aspect;

import java.lang.annotation.ElementType;
import java.lang.annotation.Retention;
import java.lang.annotation.RetentionPolicy;
import java.lang.annotation.Target;
import java.util.concurrent.TimeUnit;

/**
 * 自定义缓存注解
 * 支持设置缓存时间、同步/异步刷新等特性
 */
@Target(ElementType.METHOD)
@Retention(RetentionPolicy.RUNTIME)
public @interface Cacheable {
    
    /**
     * 缓存key，支持SpEL表达式
     * 如果为空，则使用方法名+参数作为key
     */
    String key() default "";
    
    /**
     * 缓存过期时间
     * 默认为-1，表示使用全局配置
     */
    long expireTime() default -1;
    
    /**
     * 时间单位
     */
    TimeUnit timeUnit() default TimeUnit.SECONDS;
    
    /**
     * 同步刷新时间阈值（距离过期时间）
     * 当缓存剩余时间小于此值时，触发同步刷新
     * 默认为-1，表示使用全局配置
     */
    long syncRefreshThreshold() default -1;
    
    /**
     * 异步刷新时间阈值（距离过期时间）
     * 当缓存剩余时间小于此值时，触发异步刷新
     * 默认为-1，表示使用全局配置
     */
    long asyncRefreshThreshold() default -1;
    
    /**
     * 是否允许手动刷新缓存
     * 如果为true，可以通过方法参数中的特定参数手动刷新缓存
     */
    boolean allowManualRefresh() default false;
}
