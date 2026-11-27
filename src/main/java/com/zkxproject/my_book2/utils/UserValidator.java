package com.zkxproject.my_book2.utils;

import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Component;
import org.springframework.web.server.ResponseStatusException;

import java.nio.charset.StandardCharsets;

@Component
public class UserValidator {

    // 验证用户名是否1-24个字符
    public void validateUsername(String username){
        if (username.isEmpty() || username.length() > 24){
            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,"用户名应该为1-24个字符"
            );
        }
    };

    // 验证密码是否符合8-72字节
    public void validatePassword(String password){
        if (password.length()<8 || password.getBytes(StandardCharsets.UTF_8).length >72){
            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,"密码至少8个字符，且不能超过72字节"
            );
        };
    }
}
