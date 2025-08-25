// backend/src/main/java/com/podcast/service/SubscriptionService.java
package com.podcast.service;

import com.podcast.dto.PodcastDto;
import com.podcast.model.User;

public interface SubscriptionService {
    PodcastDto subscribePodcast(Long podcastId, User user);
    void unsubscribePodcast(Long podcastId, User user);
    boolean isSubscribed(Long podcastId, User user);
}