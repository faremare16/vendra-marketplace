package com.vendra.backend.dto.category;

import java.util.List;

public record CategoryResponse(
    Long id,
    String name,
    String slug,
    String description,
    String iconUrl,
    Long parentId,
    List<CategoryResponse> subcategories
){}
