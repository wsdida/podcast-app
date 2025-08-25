// backend/src/main/java/com/podcast/dto/TrendingSearchDto.java
package com.podcast.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class TrendingSearchDto {
    private String keyword;
    private Long searchCount;
    private Integer rank;
}