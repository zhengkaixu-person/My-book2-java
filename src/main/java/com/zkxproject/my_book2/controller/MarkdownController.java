package com.zkxproject.my_book2.controller;

import com.zkxproject.my_book2.common.ApiResponse;
import com.zkxproject.my_book2.dto.markdownDto.MarkdownResponse;
import com.zkxproject.my_book2.service.MarkdownService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.MediaType;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

@RestController
@RequestMapping("/markdown")
public class MarkdownController {

    @Autowired
    MarkdownService markdownService;

    // 上传md文件接口
    @PostMapping(
            value="/upload",
            consumes = MediaType.MULTIPART_FORM_DATA_VALUE
    )
    public ApiResponse<MarkdownResponse> upload(
            Authentication authentication,
            @RequestPart("file") MultipartFile file,
            @RequestParam(value="projectId",required=false) String projectId
    ){
        Long userId = (Long) authentication.getPrincipal();

        MarkdownResponse markdownResponse = markdownService.uploadMarkdown(userId,projectId,file);
        return ApiResponse.success(markdownResponse);
    };
}
