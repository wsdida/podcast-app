// backend/src/main/java/com/podcast/util/RssParser.java
package com.podcast.util;

import com.podcast.model.Episode;
import com.podcast.model.Podcast;
import com.rometools.rome.feed.synd.*;
import com.rometools.rome.io.SyndFeedInput;
import com.rometools.rome.io.XmlReader;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;

import java.io.IOException;
import java.io.InputStream;
import java.net.HttpURLConnection;
import java.net.URL;
import java.time.LocalDateTime;
import java.time.ZoneId;
import java.util.ArrayList;
import java.util.Date;
import java.util.List;
import java.util.UUID;

@Slf4j
@Component
public class RssParser {

    public static SyndFeed parseRss(String rssUrl) throws Exception {
        int maxRetries = 3;
        int retryDelay = 5000; // 5秒
        
        for (int attempt = 1; attempt <= maxRetries; attempt++) {
            try {
                log.info("开始解析RSS (尝试 {}/{}): {}", attempt, maxRetries, rssUrl);
                
                URL url = new URL(rssUrl);
                HttpURLConnection connection = (HttpURLConnection) url.openConnection();
                // 设置连接超时和读取超时
                connection.setConnectTimeout(15000); // 15秒连接超时
                connection.setReadTimeout(30000);    // 30秒读取超时
                // 设置User-Agent，避免被某些网站屏蔽
                connection.setRequestProperty("User-Agent", "Mozilla/5.0 (Windows NT 10.0; Win64; x64) AppleWebKit/537.36 (KHTML, like Gecko) Chrome/120.0.0.0 Safari/537.36");
                
                int responseCode = connection.getResponseCode();
                log.info("HTTP响应码: {} for URL: {}", responseCode, rssUrl);
                
                if (responseCode != HttpURLConnection.HTTP_OK) {
                    throw new IOException("HTTP响应码: " + responseCode + ", 响应消息: " + connection.getResponseMessage());
                }
                
                InputStream in = connection.getInputStream();
                SyndFeedInput input = new SyndFeedInput();
                SyndFeed feed = input.build(new XmlReader(in));
                
                log.info("成功解析RSS: {} - 条目数: {}", feed.getTitle(), feed.getEntries().size());
                return feed;
            } catch (Exception e) {
                log.warn("解析RSS失败 (尝试 {}/{}): url={}, error={}", attempt, maxRetries, rssUrl, e.getMessage(), e);
                
                if (attempt == maxRetries) {
                    log.error("解析RSS最终失败: url={}, 所有重试尝试均已用尽", rssUrl, e);
                    throw new Exception("解析RSS失败: " + e.getMessage(), e);
                }
                
                // 等待后重试
                try {
                    Thread.sleep(retryDelay);
                } catch (InterruptedException ie) {
                    Thread.currentThread().interrupt();
                    throw new Exception("解析RSS被中断");
                }
            }
        }
        
        throw new Exception("解析RSS失败: 达到最大重试次数");
    }

    public Podcast extractPodcastInfo(SyndFeed feed, String rssUrl) {
        Podcast.PodcastBuilder builder = Podcast.builder()
                .title(feed.getTitle() != null ? feed.getTitle() : "未知播客")
                .description(feed.getDescription() != null ? feed.getDescription() : "")
                .rssUrl(rssUrl);

        // 提取作者信息
        if (feed.getAuthors() != null && !feed.getAuthors().isEmpty()) {
            builder.author(feed.getAuthors().get(0).getName());
        } else if (feed.getAuthor() != null) {
            builder.author(feed.getAuthor());
        }

        // 提取图片
        if (feed.getImage() != null && feed.getImage().getUrl() != null) {
            builder.imageUrl(feed.getImage().getUrl());
        } else if (feed.getEntries() != null && !feed.getEntries().isEmpty()) {
            // 尝试从第一个单集中获取图片
            SyndEntry firstEntry = feed.getEntries().get(0);
            if (firstEntry.getEnclosures() != null && !firstEntry.getEnclosures().isEmpty()) {
                // 这里可以添加更多图片提取逻辑
            }
        }

        // 提取网站链接
        if (feed.getLink() != null) {
            builder.websiteUrl(feed.getLink());
        }

        return builder.build();
    }

    public List<Episode> extractEpisodes(SyndFeed feed, Podcast podcast) {
        List<Episode> episodes = new ArrayList<>();

        if (feed.getEntries() != null) {
            for (SyndEntry entry : feed.getEntries()) {
                try {
                    Episode episode = extractEpisodeInfo(entry, podcast);
                    if (episode != null) {
                        episodes.add(episode);
                    }
                } catch (Exception e) {
                    log.warn("解析单集失败: title={}, error={}",
                            entry.getTitle() != null ? entry.getTitle() : "未知标题",
                            e.getMessage());
                }
            }
        }

        return episodes;
    }

    private Episode extractEpisodeInfo(SyndEntry entry, Podcast podcast) {
        // 必需字段检查
        if (entry.getTitle() == null || entry.getTitle().trim().isEmpty()) {
            log.warn("单集标题为空，跳过");
            return null;
        }

        Episode.EpisodeBuilder builder = Episode.builder()
                .podcast(podcast)
                .title(entry.getTitle())
                .description(entry.getDescription() != null ?
                        entry.getDescription().getValue() : "")
                .guid(entry.getUri() != null ? entry.getUri() : UUID.randomUUID().toString())
                .linkUrl(entry.getLink());

        // 设置发布时间
        Date publishDate = entry.getPublishedDate() != null ?
                entry.getPublishedDate() : entry.getUpdatedDate();

        if (publishDate != null) {
            builder.publishDate(LocalDateTime.ofInstant(
                    publishDate.toInstant(), ZoneId.systemDefault()));
        } else {
            builder.publishDate(LocalDateTime.now());
        }

        // 提取音频信息
        if (entry.getEnclosures() != null && !entry.getEnclosures().isEmpty()) {
            for (SyndEnclosure enclosure : entry.getEnclosures()) {
                if (enclosure.getType() != null &&
                        (enclosure.getType().startsWith("audio/") ||
                                enclosure.getUrl().endsWith(".mp3") ||
                                enclosure.getUrl().endsWith(".m4a"))) {
                    builder.audioUrl(enclosure.getUrl());
                    builder.audioType(enclosure.getType());
                    builder.audioLength(enclosure.getLength());
                    break;
                }
            }
        }

        // 如果没有找到音频文件，跳过这个单集
        Episode episode = builder.build();
        if (episode.getAudioUrl() == null || episode.getAudioUrl().trim().isEmpty()) {
            log.warn("单集 {} 没有音频文件，跳过", episode.getTitle());
            return null;
        }

        return episode;
    }

    public static void main(String[] args) {
        String rssUrl = "https://anchor.fm/s/108621f0c/podcast/rss";
        try {
            parseRss(rssUrl);
        }catch (Exception e){
            e.printStackTrace();
        }


    }
}