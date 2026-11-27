package com.zkxproject.my_book2.mapper;

import com.zkxproject.my_book2.entity.UserTerms;
import org.apache.ibatis.annotations.*;

import java.util.List;

@Mapper
public interface TermMapper {
    @Select("""
    SELECT * FROM user_terms
    WHERE user_id=#{user_id} AND term=#{term_name}
""")
    UserTerms findTermByUserId(
            @Param("user_id") Long user_id,
            @Param("term_name") String term_name
    );

    @Insert("""
    INSERT INTO user_terms(
        user_id,term,definition
    ) VALUES(#{user_id},#{term},#{definition})
""")
    int createTerm(
            @Param("user_id") Long user_id,
            @Param("term") String term,
            @Param("definition") String definition
    );

    @Update("""
    UPDATE user_terms
    SET definition=#{definition}
    WHERE user_id=#{user_id} AND id=#{term_id}
""")
    int updateTerm(
            @Param("user_id") Long user_id,
            @Param("term_id") Long term_id,
            @Param("definition") String definition
    );

    @Select("""
    SELECT term,definition from user_terms
    WHERE user_id=#{user_id}
""")
    List<UserTerms> selectByUserId(
            @Param("user_id") Long user_id
    );
}
