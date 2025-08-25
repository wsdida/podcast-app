// backend/src/main/java/com/podcast/dto/SearchRequest.java
package com.podcast.dto;

import lombok.Data;

@Data
public class SearchRequest {
    private String q;           // 搜索关键词
    private String type = "all"; // 搜索类型: podcast, episode, all
    private Long categoryId;    // 分类ID
    private Integer page = 0;   // 页码
    private Integer size = 20;  // 每页大小
    private String sortBy = "relevance"; // 排序字段
    private String sortDir = "desc";     // 排序方向
}