// backend/src/main/java/com/podcast/dto/SearchFacets.java
package com.podcast.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class SearchFacets {
    private List<CategoryFacet> categories;
    private List<TypeFacet> types;
}
