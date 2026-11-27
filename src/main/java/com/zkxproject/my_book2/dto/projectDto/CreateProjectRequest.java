package com.zkxproject.my_book2.dto.projectDto;

import java.util.List;

public record CreateProjectRequest(
        String title,
        String summary,
        List<String> tags
) {
}
