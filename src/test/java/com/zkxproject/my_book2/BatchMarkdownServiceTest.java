package com.zkxproject.my_book2;

import com.zkxproject.my_book2.dto.markdownDto.MarkdownResponse;
import com.zkxproject.my_book2.service.BatchMarkdownService;
import com.zkxproject.my_book2.service.MarkdownService;
import org.junit.jupiter.api.Test;
import org.springframework.mock.web.MockMultipartFile;
import org.springframework.web.multipart.MultipartFile;
import org.springframework.web.server.ResponseStatusException;
import org.springframework.http.HttpStatus;
import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

class BatchMarkdownServiceTest {
    @Test
    void continuesAfterFailureAndPreservesOrder() {
        var markdown = mock(MarkdownService.class);
        var service = new BatchMarkdownService(markdown);
        var first = new MockMultipartFile("files", "same.md", "text/markdown", "first".getBytes());
        var second = new MockMultipartFile("files", "same.md", "text/markdown", "second".getBytes());
        when(markdown.uploadMarkdown(1L, null, first)).thenThrow(new ResponseStatusException(HttpStatus.BAD_REQUEST, "解析失败"));
        when(markdown.uploadMarkdown(1L, null, second)).thenReturn(new MarkdownResponse("id", "标题", null, 0));
        var result = service.importFiles(1L, new MultipartFile[]{first, second});
        assertEquals(1, result.successCount());
        assertEquals(1, result.failedCount());
        assertEquals("解析失败", result.results().get(0).message());
        assertEquals("id", result.results().get(1).projectId());
        assertEquals(1, result.results().get(1).index());
    }

    @Test
    void rejectsOversizedBatchBeforeWriting() {
        var markdown = mock(MarkdownService.class);
        var service = new BatchMarkdownService(markdown);
        assertThrows(ResponseStatusException.class, () -> service.importFiles(1L, new MultipartFile[21]));
        MultipartFile large = mock(MultipartFile.class);
        when(large.getSize()).thenReturn(21L * 1024 * 1024);
        assertThrows(ResponseStatusException.class, () -> service.importFiles(1L, new MultipartFile[]{large}));
        verifyNoInteractions(markdown);
    }
}
