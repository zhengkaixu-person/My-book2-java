package com.zkxproject.my_book2.dto.markdownDto;

import java.util.List;

public record BatchImportResult(int total, int successCount, int failedCount, List<Item> results) {
    public record Item(int index, String fileName, boolean success,
                       String projectId, String title, String message) {}
}
