package com.podcast.scheduler;



import com.podcast.dto.SyncResult;
import com.podcast.model.Podcast;
import com.podcast.repository.PodcastRepository;
import com.podcast.service.PodcastService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

import java.time.LocalDateTime;
import java.util.List;

@Slf4j
@Component
@RequiredArgsConstructor
public class PodcastSyncScheduler {

    private final PodcastRepository podcastRepository;
    private final PodcastService podcastService;

    // 每小时执行一次同步任务
    //@Scheduled(fixedRate = 3600000) // 1小时
    public void syncPodcasts() {
        log.info("开始执行定时播客同步任务");
        try {
            // 查找需要同步的播客（上次同步时间超过1小时的）
            LocalDateTime oneHourAgo = LocalDateTime.now().minusHours(1);
            List<Podcast> podcastsToSync = podcastRepository.findByLastSyncBefore(oneHourAgo);

            log.info("找到 {} 个需要同步的播客", podcastsToSync.size());

            int successCount = 0;
            int failureCount = 0;
            for (Podcast podcast : podcastsToSync) {
                try {
                    SyncResult result = podcastService.syncPodcast(podcast.getId());
                    if (result.getSuccess()) {
                        successCount++;
                        log.info("播客 {} 同步成功，新增 {} 个单集",
                                podcast.getTitle(), result.getNewEpisodes());
                    } else {
                        failureCount++;
                        log.warn("播客 {} 同步失败: {}",
                                podcast.getTitle(), result.getMessage());
                    }
                } catch (Exception e) {
                    failureCount++;
                    log.error("同步播客 {} 时发生异常: {}", podcast.getTitle(), e.getMessage());
                }
            }

            log.info("定时同步任务完成 - 成功: {}, 失败: {}", successCount, failureCount);

        } catch (Exception e) {
            log.error("执行定时同步任务时发生异常: {}", e.getMessage());
        }
    }
}