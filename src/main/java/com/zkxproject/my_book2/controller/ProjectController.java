package com.zkxproject.my_book2.controller;

import com.zkxproject.my_book2.entity.ProjectDocuments;
import com.zkxproject.my_book2.dto.markdownDto.BatchImportResult;
import com.zkxproject.my_book2.entity.UserTerms;
import com.zkxproject.my_book2.service.BatchMarkdownService;
import org.springframework.http.MediaType;
import org.springframework.web.multipart.MultipartFile;
import tools.jackson.core.type.TypeReference;
import com.zkxproject.my_book2.common.ApiResponse;
import com.zkxproject.my_book2.dto.projectDto.CreateProjectRequest;
import com.zkxproject.my_book2.dto.projectDto.ProjectListResponse;
import com.zkxproject.my_book2.entity.Project;
import com.zkxproject.my_book2.service.ProjectService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;
import tools.jackson.databind.JsonNode;
import tools.jackson.databind.json.JsonMapper;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/projects")
public class ProjectController {
    @Autowired
    private BatchMarkdownService batchMarkdownService;

    @PostMapping(value = "/batchImport", consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    public ApiResponse<BatchImportResult> batchImport(
            Authentication authentication,
            @RequestPart("files") MultipartFile[] files) {
        Long userId = (Long) authentication.getPrincipal();
        return ApiResponse.success(batchMarkdownService.importFiles(userId, files));
    }
    @Autowired
    ProjectService projectService;
    @Autowired
    private JsonMapper jsonMapper;

    @PostMapping("/new")
    private ApiResponse<Map<String,String>> newProject(
            Authentication authentication,
            @RequestBody CreateProjectRequest createProjectRequest
    ){
       /* 这是Spring-Security中的authentication 这是Spring MVC中的一个特殊的
                一个bean*/
        Long userId = (Long) authentication.getPrincipal();
        String projectId = projectService.createProject(userId, createProjectRequest);
        return ApiResponse.success(Map.of("projectId", projectId));
    };

    @PostMapping("/getList")
    private ApiResponse<List<Project>> getList(Authentication authentication){
        Long userId = (Long) authentication.getPrincipal();
        return ApiResponse.success(projectService.selectAllByUserId(userId));
    }

    @PostMapping("getProjectById")
    private ApiResponse<ProjectDocuments> getProjectById(
            @RequestParam("projectId") String projectId
    ){
        ProjectDocuments pd =  projectService.selectProjectDocumentById(projectId);
        return ApiResponse.success(pd);
    };

    @PostMapping("/saveDocument")
    private ApiResponse<String> saveDocument(
            Authentication authentication,
            @RequestBody ProjectDocuments projectDocuments
    ){
        Long userId = (Long) authentication.getPrincipal();
        int updateNum = projectService.updateDocument(
                userId,  projectDocuments
        );
        if(updateNum<= 0 ){
            return ApiResponse.fail(202,"更新失败");
        }
        return ApiResponse.success("更新成功");
    };

    @PostMapping("/rename")
    public ApiResponse<String> rename(
            Authentication authentication,
            @RequestBody Map<String,String> body){
        Long userId = (Long) authentication.getPrincipal();
        String projectId = body.get("projectId");
        String newName = body.get("newName");
        projectService.rename(userId,projectId,newName);
        return ApiResponse.success("修改成功");
    }

    @PostMapping("/delete")
    public ApiResponse<String> delete(
            Authentication authentication,
            @RequestBody Map<String,String> body){
        Long userId = (Long) authentication.getPrincipal();
        String projectId = body.get("projectId");
        projectService.deleteProject(
                userId,projectId
        );
        return ApiResponse.success("删除成功");
    }

    @PostMapping("/batchDelete")
    public ApiResponse<String> batchDelete(
            Authentication authentication,
            @RequestBody Map<String,Object> body
    ){
        Long userId = (Long) authentication.getPrincipal();
        List<String> projectIds = (List<String>) body.get("projectIds");
        projectService.batchDelete(userId,projectIds);
        return ApiResponse.success("批量删除成功");
    }

    @PostMapping("/orderProject")
    public ApiResponse<String> orderProject(
            Authentication authentication,
            @RequestBody Map<String,Object> body
    ){
        Long userId = (Long) authentication.getPrincipal();
        List<String> projectIds = (List<String>) body.get("projectIds");
        projectService.orderProject(userId,projectIds);
        return ApiResponse.success("操作成功");
    }

    @PostMapping("/editTerm")
    public ApiResponse<String> editTerm(
            Authentication authentication,
            @RequestBody Map<String,Object> body
    ){
        Long userId = (Long) authentication.getPrincipal();
        String termName = body.get("termName").toString();
        String definition = body.get("definition").toString();
        projectService.editTerm(userId,termName,definition);
        return ApiResponse.success("添加注解成功");
    }

    @PostMapping("/getTerms")
    public ApiResponse<List<UserTerms>> getTerms(
            Authentication authentication
    ){
        Long userId = (Long) authentication.getPrincipal();
        return ApiResponse.success(projectService.selectByUserId(userId));
    }
}
