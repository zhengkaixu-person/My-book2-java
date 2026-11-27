package com.zkxproject.my_book2.service;

import com.zkxproject.my_book2.dto.markdownDto.BatchImportResult;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;
import org.springframework.web.server.ResponseStatusException;
import java.util.ArrayList;

@Service
public class BatchMarkdownService {
    private final MarkdownService markdownService;

    public BatchMarkdownService(MarkdownService markdownService) {
        this.markdownService = markdownService;
    }

    // 批次不加事务；调用另一个 Bean，让每个文件使用独立事务。
    public BatchImportResult importFiles(Long userId, MultipartFile[] files) {
        if (files == null || files.length == 0 || files.length > 20) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "每次请选择1至20个MD文件");
        }
        long totalSize = 0;
        for (MultipartFile file : files) if (file != null) totalSize += file.getSize();
        if (totalSize > 20L * 1024 * 1024) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "文件总大小不能超过20MB");
        }
        var results = new ArrayList<BatchImportResult.Item>();
        int successCount = 0;
        for (int i = 0; i < files.length; i++) {
            MultipartFile file = files[i];
            String name = file == null ? "" : file.getOriginalFilename();
            try {
                if (name == null || !name.toLowerCase(java.util.Locale.ROOT).endsWith(".md")) {
                    throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "只支持上传.md文件");
                }
                var result = markdownService.uploadMarkdown(userId, null, file);
                results.add(new BatchImportResult.Item(i, name, true, result.projectId(), result.title(), "导入成功"));
                successCount++;
            } catch (ResponseStatusException e) {
                results.add(new BatchImportResult.Item(i, name, false, null, null, e.getReason()));
            } catch (Exception e) {
                results.add(new BatchImportResult.Item(i, name, false, null, null, "导入失败，请检查文件或服务端日志"));
            }
        }
        return new BatchImportResult(files.length, successCount, files.length - successCount, results);
    }
}
