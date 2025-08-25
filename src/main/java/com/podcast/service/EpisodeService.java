package com.podcast.service;

import com.podcast.dto.EpisodeDto;
import com.podcast.dto.PaginationDto;
import com.podcast.model.User;
import org.springframework.data.domain.Pageable;

public interface EpisodeService {

    PaginationDto<EpisodeDto> getLatestEpisodes(Pageable pageable, User user);
}
