package com.zkxproject.my_book2.service;

import com.zkxproject.my_book2.entity.MarkdownImports;
import com.zkxproject.my_book2.entity.Project;
import com.zkxproject.my_book2.mapper.ProjectDocumentMapper;
import com.zkxproject.my_book2.mapper.ProjectMapper;
import org.commonmark.node.*;
import com.zkxproject.my_book2.common.ApiResponse;
import com.zkxproject.my_book2.dto.markdownDto.MarkdownResponse;
import com.zkxproject.my_book2.mapper.MarkdownMapper;
import com.zkxproject.my_book2.utils.MarkdownParser;
import org.commonmark.node.Node;
import org.commonmark.renderer.text.TextContentRenderer;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.security.core.parameters.P;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.multipart.MultipartFile;
import org.springframework.web.server.ResponseStatusException;
import tools.jackson.databind.JsonNode;

import java.io.IOException;
import java.nio.ByteBuffer;
import java.nio.charset.CharacterCodingException;
import java.nio.charset.StandardCharsets;
import java.util.UUID;


@Service
public class MarkdownService {

    @Autowired
    ProjectDocumentMapper projectDocumentMapper;

    @Autowired
    ProjectMapper projectMapper;

    @Autowired
    MarkdownMapper markdownMapper;

    @Autowired
    MarkdownParser  markdownParser;

    @Transactional
    // 上传文件，并处理对应的文件，然后解析成前端需要的json
    public MarkdownResponse uploadMarkdown(Long userId, String projectId,MultipartFile file) {
        if(file==null||file.isEmpty()){
            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,"请选择非空的MD文件"
            );
        }
        String filename = file.getOriginalFilename();
        if(filename==null||!filename.toLowerCase().endsWith("md")){
            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,"只支持上传.md文件"
            );
        }
        if(file.getSize()>10*1024*1024){
            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,"文件不能超过10MB"
            );
        }
        if(userId==null){
            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,"用户不存在"
            );
        };

        byte[] originalBytes;
        String markdownText;
        try{
            // 原始字节，以后保存原始MD文件使用
            originalBytes = file.getBytes();

            // 按UTF-8读取：以后解析正文使用
            markdownText = StandardCharsets.UTF_8.newDecoder().decode(ByteBuffer.wrap(originalBytes))
                            .toString();
        }   catch (CharacterCodingException e){
            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,"请上传UTF-8编码的MD文件"
            );
        }   catch (IOException e){
            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,"读取上传文件失败",e
            );
        }

        // 去掉某些UTF-8文件开头的BOM标记
        if(markdownText.startsWith("\uFEFF")){
            markdownText = markdownText.substring(1);
        }

        Node document = markdownParser.parse(markdownText);
        JsonNode contentJson = markdownParser.toTiptap(document);

        String title = getTitle(document,filename);
        String contentText = TextContentRenderer.builder().build().render(document);
        // 用户新增md
        if (projectId == null || projectId.isBlank()) {
            String newProjectId = UUID.randomUUID().toString();

            // 1. 保存项目基本信息
            int projectRows = projectMapper.createProject(
                    newProjectId,
                    userId,
                    title,
                    "",
                    "[]"
            );
            if (projectRows != 1) {
                throw new IllegalStateException("创建项目失败");
            }
            // 2. 保存解析后的正文
            int documentRows = projectDocumentMapper.createProjectDocument(
                    newProjectId,
                    contentJson.toString(),
                    contentText
            );
            if (documentRows != 1) {
                throw new IllegalStateException("保存正文失败");
            }
            // 3. 保存原始Markdown和导入记录
            MarkdownImports mi = new MarkdownImports();
            mi.setId(UUID.randomUUID().toString());
            mi.setUserId(userId);
            mi.setProjectId(newProjectId);
            mi.setFileName(filename);

            // 4. 从原始字节回复UTF-8文字，保留解析前的内容
            mi.setOriginalContent(
                    new String(originalBytes, StandardCharsets.UTF_8)
            );
            mi.setImportMode("CREATED");
            mi.setParsedMetadata("{}");
            mi.setWarnings("[]");
            if(markdownMapper.insertImport(mi) != 1){
                throw new IllegalStateException("保存导入记录失败");
            }
            return new MarkdownResponse(
                    newProjectId,title,contentJson,0L
            );

        } else {
            // 追加到已有笔记 （ 不允许增加笔记后面）
            Project project = projectMapper.findProjectById(userId,projectId);
            if (project == null) {
                throw new ResponseStatusException(
                        HttpStatus.BAD_REQUEST,"未找到该笔记"
                );
            }
        }
        return new MarkdownResponse("123", "123", contentJson, 123);
    }

    // 通过解析器之后的contentJson获取title
    private String getTitle(Node document,String filename) {
        TextContentRenderer renderer =
                TextContentRenderer.builder().build();
        for(Node node = document.getFirstChild();
        node!=null;node = node.getNext()){
            if(node instanceof Heading heading && heading.getLevel()==1){
                String title = renderer.render(node).strip();
                if(!title.isEmpty()){
                    return title;
                }
            }
        }
        return filename.substring(0, filename.length() - 3).strip();
    }

}
