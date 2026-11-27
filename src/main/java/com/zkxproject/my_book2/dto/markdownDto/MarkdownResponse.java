package com.zkxproject.my_book2.dto.markdownDto;

import tools.jackson.databind.JsonNode;

public record MarkdownResponse(
        String projectId,
        String title,
        JsonNode contentJson,
        long version
) {


}
