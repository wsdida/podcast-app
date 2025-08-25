package com.podcast.model;

import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import org.hibernate.annotations.CreationTimestamp;
import org.hibernate.annotations.UpdateTimestamp;

import java.time.LocalDateTime;

@Entity
@Table(name = "episodes")
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class Episode {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne
    @JoinColumn(name = "podcast_id", nullable = false)
    private Podcast podcast;

    @Column(nullable = false)
    private String title;

    @Column(columnDefinition = "TEXT")
    private String description;

    @Column(name = "audio_url", nullable = false)
    private String audioUrl;

    @Column(name = "audio_length")
    private Long audioLength;

    @Column(name = "audio_type")
    private String audioType;

    private Integer duration;

    @Column(unique = true)
    private String guid;

    @Column(name = "link_url")
    private String linkUrl;

    @Column(name = "is_explicit")
    private Boolean explicit = false;

    @Column(name = "publish_date")
    private LocalDateTime publishDate;

    private Integer season;

    @Column(name = "episode")
    private Integer episodeNumber;

    @Column(name = "episode_type")
    private String episodeType = "full";

    @Column(name = "transcript_url")
    private String transcriptUrl;

    @Column(name = "chapters_url")
    private String chaptersUrl;

    @CreationTimestamp
    @Column(name = "created_at")
    private LocalDateTime createdAt;

    @UpdateTimestamp
    @Column(name = "updated_at")
    private LocalDateTime updatedAt;
}