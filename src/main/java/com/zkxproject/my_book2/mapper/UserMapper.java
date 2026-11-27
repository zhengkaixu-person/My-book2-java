package com.zkxproject.my_book2.mapper;

import com.zkxproject.my_book2.entity.Users;
import org.apache.ibatis.annotations.*;


@Mapper
public interface UserMapper {

    // 通过用户名查找用户信息
    @Select("""
    Select id,
           username,
           password_hash,
           recovery_code_hash,
           status,
           created_at,
           updated_at
    From users
    Where username = #{username}
""")
    Users selectByUsername(@Param("username") String username);

    @Insert("""
    INSERT INTO users(
                      username,
                      password_hash,
                      recovery_code_hash
    )
    VALUES(
           #{username},
           #{password_hash},
           #{recovery_code_hash}
    )
""")
    int insert(@Param("username") String username, @Param("password_hash") String password_hash, @Param("recovery_code_hash") String recovery_code_hash);

    //  按照id查询获取用户所有信息
    @Select("""
    SELECT * FROM users WHERE id = #{id}
""")
    Users selectById(@Param("id") Long id);

    // 更新用户密码
    @Update("""
    UPDATE users
    SET password_hash=#{passwordHash},
        recovery_code_hash=#{recoveryCodeHash}
    WHERE username=#{username}
    AND recovery_code_hash=#{oldRecoveryCodeHash}
""")
    int UpdateUser(@Param("passwordHash") String passwordHash, @Param("recoveryCodeHash") String recoveryCodeHash, @Param("username") String username,@Param("oldRecoveryCodeHash" ) String oldRecoveryCodeHash);
}

