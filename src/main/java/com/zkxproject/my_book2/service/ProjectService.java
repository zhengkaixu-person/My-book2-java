package com.zkxproject.my_book2.service;

import com.zkxproject.my_book2.common.ApiResponse;
import com.zkxproject.my_book2.dto.projectDto.CreateProjectRequest;
import com.zkxproject.my_book2.dto.projectDto.ProjectListResponse;
import com.zkxproject.my_book2.entity.Project;
import com.zkxproject.my_book2.entity.ProjectDocuments;
import com.zkxproject.my_book2.entity.UserTerms;
import com.zkxproject.my_book2.mapper.ProjectDocumentMapper;
import com.zkxproject.my_book2.mapper.ProjectMapper;
import com.zkxproject.my_book2.mapper.TermMapper;
import io.swagger.v3.core.util.Json;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;
import tools.jackson.core.type.TypeReference;
import tools.jackson.databind.JsonNode;
import tools.jackson.databind.json.JsonMapper;

import java.sql.Timestamp;
import java.util.*;

@Service
public class ProjectService {
    // 1. 引入自己写的ProjectMapper

    @Autowired
    ProjectMapper projectMapper;
    @Autowired
    JsonMapper jsonMapper;
    @Autowired
    ProjectDocumentMapper projectDocumentMapper;
    @Autowired
    TermMapper termMapper;

    // 2. 当前Service的构造函数
    public ProjectService(ProjectMapper projectMapper, JsonMapper jsonMapper) {
        this.projectMapper = projectMapper;
        this.jsonMapper = jsonMapper;
    }


    // 3.本次重点：Transcational 是Spring的事务注解。要么同时成功，要么一起失败
    @Transactional
    public String createProject(Long userId, CreateProjectRequest request) {
        // 1. 校验标题
        if(request == null || request.title()==null){
            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,"标题不能为空"
            );
        }
        String title=request.title();
        if(title.isEmpty()||title.length()>80){
            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,"标题应为1~80个字符"
            );
        }

        // 2. 整理摘要和标签
        String summary=request.summary() == null ? "" : request.summary();

        if(summary.length()>1000){
            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,"摘要不能超过1000个字符"
            );
        }



        List<String> tags=request.tags()==null ? new ArrayList<String>() : request.tags();

        for(String tag:tags){
            if(tag.isEmpty()||tag.isBlank()){
                throw new ResponseStatusException(
                        HttpStatus.BAD_REQUEST,"标签不能为空"
                );
            }
        }

        String tagsJson=jsonMapper.writeValueAsString(tags);

        // 3. 生成项目ID和空白正文
        String projectId = UUID.randomUUID().toString();

        String content_json = """
                {
                    "type":"doc",
                    "content":[
                    {"type":"paragraph"}
                    ]
                    }
                """;

        // 4. 保存基本信息
        int projectRows = projectMapper.createProject(
                projectId,userId,title,summary,tagsJson
        );
        if(projectRows!=1){
            throw new IllegalStateException("创建项目失败");
        }

        // 5.保存空白正文
        int documentRows = projectDocumentMapper.createProjectDocument(
                projectId,content_json,""
        );
        if(documentRows!=1){
            throw new IllegalStateException("初始化正文失败");
        }
     return projectId;
    }

    // 查询用户所有的笔记
    public List<Project> selectAllByUserId(Long userId) {
       return projectMapper.selectProjectsByUserId(userId);
    }


    // 通过projectId查询文章信息 projectDocument
        public ProjectDocuments selectProjectDocumentById(String projectId) {

        if(projectId==null){
            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,"笔记不存在"
            );
        }
        ProjectDocuments pd = projectDocumentMapper.selectProjectDocuments(projectId);
        if(pd==null){
            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,"笔记查询失败"
            );
        }
            return projectDocumentMapper.selectProjectDocuments(projectId);
    }

    // 更新文章
    public int updateDocument(Long userId,ProjectDocuments projectDocuments) {

        if (projectDocuments.getProjectId() == null) {
            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST, "文档id无效"
            );
        }

        ProjectDocuments pd = selectProjectDocumentById(projectDocuments.getProjectId());

        Project project = projectMapper.selectByUserIdAndProjectId(userId, projectDocuments.getProjectId());
        if(project==null){
            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,"暂无该文章编辑权限"
            );
        }
        if(pd.getVersion()!=projectDocuments.getVersion()){
            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,"当前更新版本无效"
            );
        }
        JsonNode document = jsonMapper.readTree(projectDocuments.getContentJson());
        String contentText = toContentText(document);

        Date updated_at = new Date();
        int resultNum = projectDocumentMapper.updateProjectDocument(projectDocuments.getProjectId(),projectDocuments.getContentJson(),contentText,updated_at);

        if(resultNum!=1){
            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,"更新失败"
            );
        }
        return resultNum;
    }

    // 通过projectId 获取project
    public Project selectProjectById(Long userId,String projectId) {
        if(projectId==null){
            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,"未找到该笔记"
            );
        }

        return projectMapper.findProjectById(userId,projectId);
    }

    // 重命名文章
    public void rename(Long userId,String projectId, String newName) {
        ProjectDocuments projectDocuments = selectProjectDocumentById(projectId);
        Project project = selectProjectById(userId, projectId);

        if(project==null || projectDocuments==null){
            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,"不存在该项目"
            );
        }
        project.setTitle(newName);
        int projectNum = projectMapper.renameProject(
                project,userId
        );
        if(projectNum!=1){
            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,"文章列表更新失败"
            );
        }
    }

    // 删除文章
    @Transactional
    public void deleteProject(Long userId,String projectId) {
        Project project = selectProjectById(userId, projectId);
        if (project == null) {
            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,"文章不存在"
            );
        }
        int deleteProjectNum = projectMapper.deleteById(
                projectId,userId
        );
        if(deleteProjectNum!=1){
            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,"删除失败"
            );
        }
    }

    // 批量删除
    public void batchDelete(Long userId, List<String> projectIds) {
        try{
            for(String projectId : projectIds){
                deleteProject(userId,projectId);
            }
        } catch(Exception e){
            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,"批量操作失败"
            );
        }
    }

    // 将 Tiptap JSON 转成纯文字
    private String toContentText(JsonNode document) {
        StringBuilder result = new StringBuilder();

        appendText(document, result);

        // 删除最后多余的换行，保留正文中的空格
        while (result.length() > 0
                && result.charAt(result.length() - 1) == '\n') {
            result.deleteCharAt(result.length() - 1);
        }

        return result.toString();
    }

    // 递归处理当前节点
    private void appendText(JsonNode node, StringBuilder result) {
        String type = node.path("type").asText("");

        // 1. 文本节点：提取文字
        if ("text".equals(type)) {
            result.append(node.path("text").asText(""));
            return;
        }

        // 2. 手动换行节点
        if ("hardBreak".equals(type)) {
            result.append('\n');
            return;
        }

        // 3. 继续处理当前节点的所有孩子
        JsonNode children = node.path("content");

        if (children.isArray()) {
            for (JsonNode child : children) {
                appendText(child, result);
            }
        }

        // 4. 块级内容结束时换行，避免两段文字粘在一起
        boolean block = switch (type) {
            case "paragraph", "heading", "codeBlock",
                 "blockquote", "listItem", "bulletList",
                 "orderedList", "tableRow", "horizontalRule" -> true;
            default -> false;
        };

        if (block
                && result.length() > 0
                && result.charAt(result.length() - 1) != '\n') {
            result.append('\n');
        }
    }

    // 文章排序
    @Transactional
    public void orderProject(Long userId,List<String> projectIds) {
        // 1.校验参数
        if(projectIds==null || projectIds.size()==0){
            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,"排序列表不能为空"
            );
        }

        // 2.检查空ID和重复ID
        Set<String> uniqueIds = new HashSet<String>();
        for(String projectId : projectIds){
            if(projectId==null || projectId.isBlank()){
                throw new ResponseStatusException(
                        HttpStatus.BAD_REQUEST,"项目ID不能为空"
                );
            }
        }

        // 3.按照数组顺序更新排序值
        for(int i = 0;i<projectIds.size();i++){
            String projectId = projectIds.get(i);

            int rows = projectMapper.updateSortOrder(
                    userId,projectId,i
            );
            if(rows!=1){
                throw new ResponseStatusException(
                        HttpStatus.BAD_REQUEST,"项目不存在或排序保存失败"
                );
            }
        }
    }
    
    // 添加注解
    public void editTerm(Long userId,String termName,String definition) {
        if(definition==null || definition.isBlank()){
            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,"注解不能为空"
            );
        }
        if(termName==null || termName.strip().length() < 2 ||termName.isBlank()){
            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,"可以标记的文字至少超过2个字"
            );
        }
        // 判断是否有相同的注解,如果有就更新，如果没有就添加
        UserTerms ut = termMapper.findTermByUserId(userId,termName);
        if(ut==null){
            // 说明并没有这个注解
            int addNum = termMapper.createTerm(userId,termName,definition);
            if(addNum!=1){
                throw new ResponseStatusException(
                        HttpStatus.BAD_REQUEST,"添加失败"
                );
            }
        }else{
            Long termId = ut.getId();
            int updateNum = termMapper.updateTerm(userId,termId,definition);
            if(updateNum!=1){
                throw new ResponseStatusException(
                        HttpStatus.BAD_REQUEST,"更新失败"
                );
            }
        }
    }

    // 根据用户id查询所有注解
    public List<UserTerms> selectByUserId(Long userId) {
        if(userId==null){
            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,"用户不存在"
            );
        }
        return termMapper.selectByUserId(userId);
    }
}
