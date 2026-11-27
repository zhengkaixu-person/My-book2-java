package com.zkxproject.my_book2.mapper;


import com.zkxproject.my_book2.entity.Project;
import com.zkxproject.my_book2.entity.ProjectDocuments;
import org.apache.ibatis.annotations.*;
import org.springframework.security.core.parameters.P;

import java.util.Date;
import java.util.List;

@Mapper
public interface ProjectMapper {

    // 保存笔记基本信息
    @Insert("""
            INSERT INTO projects(
            id,user_id,title,summary,tags)
            VALUES(
            #{id},#{user_id},#{title},#{summary},#{tags})
            """)
    int createProject(
            @Param("id") String id,
            @Param("user_id") Long user_id,
            @Param("title") String title,
            @Param("summary") String summary,
            @Param("tags") String tags
    );


    // 查询用户所有的笔记
    @Select("""
            SELECT * FROM projects
            WHERE user_id =#{user_id}
            ORDER BY  sort_order ASC, updated_at DESC,id ASC 
            """)
    List<Project> selectProjectsByUserId(@Param("user_id") Long userId);

    // 根据project_id查询笔记
    @Select("""
    SELECT * FROM projects
    WHERE user_id =#{userId} AND id =#{project_id}
""")
    Project findProjectById(@Param("userId") Long userId, @Param("project_id") String project_id);

    // 更新项目列表数据
    @Update("""
    UPDATE projects
    SET title=#{title},summary=#{summary},tags=#{tags},updated_at=#{updatedAt}
    WHERE id=#{project_id}
""")
    int updateProjectTitle(
            @Param("project_id") String project_id,
            @Param("title") String title,
            @Param("summary") String summary,
            @Param("tags")  String tags,
            @Param("updatedAt") Date updatedAt
    );
    // 通过用户id和projectId获取文章
    @Select("""
    SELECT * FROM projects
    WHERE user_id=#{user_id} AND id=#{project_id} 

""")
    Project selectByUserIdAndProjectId(@Param("user_id") Long user_id, @Param("project_id") String project_id);

    // 修改项目信息
    @Update("""
    UPDATE projects
    SET 
        title = #{project.title}, updated_at = CURRENT_TIMESTAMP(3)
    WHERE id=#{project.id} AND user_id=#{user_id}
""")
    int renameProject(
            @Param("project") Project project,
            @Param("user_id") Long user_id
    );

    // 删除文章
    @Delete("""
    DELETE FROM projects
    WHERE id=#{project_id} AND user_id=#{user_id}
""")
    int deleteById(@Param("project_id") String project_id,
                   @Param("user_id") Long user_id);

    // 排序
    @Update("""
    UPDATE projects 
    SET
        sort_order = #{sort_order}
    WHERE id=#{project_id} AND user_id=#{user_id}
""")
    int updateSortOrder(@Param("user_id") Long user_id,@Param("project_id") String project_id, @Param("sort_order") int sort_order);
}
