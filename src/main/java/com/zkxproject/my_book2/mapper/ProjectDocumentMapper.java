package com.zkxproject.my_book2.mapper;

import com.zkxproject.my_book2.entity.Project;
import com.zkxproject.my_book2.entity.ProjectDocuments;
import org.apache.ibatis.annotations.*;

import java.util.Date;

@Mapper
public interface ProjectDocumentMapper {


    // 保存笔记正文
    @Insert("""
    INSERT INTO project_documents(
        project_id,content_json,content_text
    )
    VALUES (
            #{project_id},#{content_json},#{content_text}
    )
""")
    int createProjectDocument(
            @Param("project_id") String project_id,
            @Param("content_json") String content_json,
            @Param("content_text") String content_text
    );
    // 更新项目文章
    @Update("""
    UPDATE project_documents
    SET 
        content_json=#{contentJson},content_text=#{contentText},
        version=#{version},updated_at=#{updatedAt}
    WHERE id=#{project_id}
""")
    int updateProjectContent(
            @Param("project_id") String project_id,
            @Param("contentJson") String contentJson,
            @Param("contentText") String contentText,
            @Param("version") String version,
            @Param("updatedAt")  String updatedAt
    );
    // 通过项目id获取文章
    @Select("""
    SELECT * FROM project_documents
    WHERE project_id =#{project_id}
""")
    ProjectDocuments selectProjectDocuments(@Param("project_id") String project_id);

    // 根据projectId 更新文章
    @Update("""
    UPDATE project_documents
    SET
        content_json=#{content_json},
        content_text=#{content_text},
        version=version+1,
        updated_at=#{updated_at}
    WHERE project_id=#{project_id}

""")
    int updateProjectDocument(
            @Param("project_id") String project_id,
            @Param("content_json") String content_json,
            @Param("content_text") String content_text,
            @Param("updated_at") Date updated_at
    );

    // 修改文章信息
    @Update("""
        UPDATE project_documents
        SET content_json = #{document.contentJson},
            content_text = #{document.contentText},
            version = version + 1,
            updated_at = CURRENT_TIMESTAMP(3)
        WHERE project_id = #{document.projectId}
          AND EXISTS (
              SELECT 1
              FROM projects
              WHERE id = #{document.projectId}
                AND user_id = #{userId}
          )
        """)
    int updateProjectDocumentByUserId(
            @Param("document") ProjectDocuments document,
            @Param("userId") Long userId
    );

    // 删除文章内容
    @Delete("""
    DELETE FROM project_documents
    WHERE project_id=#{project_id}
""")
    int deleteById(@Param("project_id") String project_id);
}

