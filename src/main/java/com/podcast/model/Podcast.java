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
@Table(name = "podcasts")
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class Podcast {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false)
    private String title;

    @Column(columnDefinition = "TEXT")
    private String description;

    private String author;
    private String email;
    private String imageUrl;

    @Column(unique = true, nullable = false)
    private String rssUrl;

    private String websiteUrl;
    private String language = "zh-CN";
    private String copyright;

    @Column(name = "is_explicit")
    private Boolean explicit = false;

    @ManyToOne
    @JoinColumn(name = "category_id")
    private Category category;

    @Column(name = "is_active")
    private Boolean active = true;

    @Column(name = "sync_status")
    private String syncStatus = "pending";

    @Column(name = "last_sync")
    private LocalDateTime lastSync;

    @Column(name = "next_sync")
    private LocalDateTime nextSync;

    @CreationTimestamp
    @Column(name = "created_at")
    private LocalDateTime createdAt;

    @UpdateTimestamp
    @Column(name = "updated_at")
    private LocalDateTime updatedAt;
}