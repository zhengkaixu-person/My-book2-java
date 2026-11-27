package com.zkxproject.my_book2.mapper;


import com.zkxproject.my_book2.entity.MarkdownImports;
import org.apache.ibatis.annotations.Insert;
import org.apache.ibatis.annotations.Mapper;

@Mapper
public interface MarkdownMapper {

    @Insert("""
        INSERT INTO markdown_imports (
            id,
            user_id,
            project_id,
            file_name,
            original_content,
            import_mode,
            parsed_metadata,
            warnings
        )
        VALUES (
            #{id},
            #{userId},
            #{projectId},
            #{fileName},
            #{originalContent},
            #{importMode},
            #{parsedMetadata},
            #{warnings}
        )
        """)
    int insertImport(MarkdownImports record);
}
