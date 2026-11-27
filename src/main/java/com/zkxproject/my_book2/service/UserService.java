package com.zkxproject.my_book2.service;

import com.zkxproject.my_book2.common.ApiResponse;
import com.zkxproject.my_book2.config.PasswordConfig;
import com.zkxproject.my_book2.dto.*;
import com.zkxproject.my_book2.entity.Users;
import com.zkxproject.my_book2.mapper.UserMapper;
import com.zkxproject.my_book2.utils.UserHashUtils;
import com.zkxproject.my_book2.utils.UserValidator;
import org.apache.catalina.User;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;

import java.nio.charset.StandardCharsets;
import java.security.SecureRandom;
import java.util.Base64;
import java.util.DuplicateFormatFlagsException;

@Service
public class UserService {
    @Autowired
    UserMapper userMapper;

    @Autowired
    PasswordEncoder passwordEncoder;

    @Autowired
    JwtService jwtService;

    @Autowired
    UserHashUtils userHashUtils;

    @Autowired
    UserValidator userValidator;
    // 查验用户是否存在
    public Users findByUsername(String name){
        return userMapper.selectByUsername(name);
    }

    // 注册用户
    public RegisterResponse register(RegisterRequest request) {

        // 1. 判断用户名/密码是否为空
        if(request ==null
        || request.username()==null
        || request.password()==null){
            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,"用户名和密码不能为空！"
            );
        }
        String username = request.username().strip().toLowerCase();
        String password = request.password();
        userValidator.validateUsername(username);
        userValidator.validatePassword(password);
        // 4. 检查用户名是否已经存在
        if(userMapper.selectByUsername(username)!=null){
            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,"用户名已经存在"
            );
        };

        // 5. 用工具类生成恢复码和hash码
        String[]  recoveryCodeList=userHashUtils.getRecoveryAndHash();
        String recoveryCodeHash =recoveryCodeList[0];
        String recoveryCode =recoveryCodeList[1];
                String passwordHash = passwordEncoder.encode(password);

        // 7. 保存到数据库
        try{
            userMapper.insert(username,passwordHash,recoveryCodeHash);

        } catch(DuplicateFormatFlagsException e){
            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,"用户名已存在"
            );
        }
        // 8. 返回用户名和恢复码原文，不返回密码

        return new RegisterResponse(username,recoveryCode,null);
    }

    // 用户登录
    public LoginResponse login(LoginRequest request) {
        String username = request.username().strip().toLowerCase();
        String password = request.password();
        Users user = findByUsername(username);
        if(username==null||password==null){
            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,"用户名和密码不能为空"
            );
        }
        if(user==null){
            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,"用户名不存在"
            );
        }
        // 所以密码哈希需要使用的是PasswordEncoder.matchs(需要验证的密码，数据库里的密码）
        if(user.getUsername().equals(username) && passwordEncoder.matches(password,user.getPasswordHash())){
            String token = jwtService.getToken(user.getId());
            return new LoginResponse(token);
        }else{
            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,"密码错误请重新输入！"
            );
        }
    }

    // 通过token 查询用户id
    public UserSeachResponse findByToken(String token){
        Long id = jwtService.getIdFromToken(token);
        if(id==null){
            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,"用户不存在"
            );
        }
        Users user = userMapper.selectById(id);
        if(user==null){
            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,"未找到该用户！"
            );
        }
        return new UserSeachResponse(user.getId(),
                user.getUsername());
    }

    // 验证用户找回密码的时候的恢复码
    public Boolean checkRecoveryCode(String username, String recoveryCode){

        if(username==null||recoveryCode==null){
            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,"用户名或恢复码不能为空"
            );
        };
        Users user = userMapper.selectByUsername(username);
        if(user==null){
            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,"用户不存在"
            );
        }

        if(user.getUsername().equals(username) && !passwordEncoder.matches(recoveryCode,user.getRecoveryCodeHash())){
            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,"恢复码不正确，请重新输入"
            );
        }
        return true;
    }

    // 用户修改密码
    public RegisterResponse changePassword(String username, String password, String recoveryCode){

        // 这里要注意，一般的用户名都要strip和toLowerCase
        username=username.strip().toLowerCase();
        userValidator.validateUsername(username);
        userValidator.validatePassword(password);
        if(username==null||password==null||recoveryCode==null){
            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,"参数不正确"
            );
        }

        Users user = userMapper.selectByUsername(username);
        if(user==null){
            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,"用户不存在"
            );
        };
        if(passwordEncoder.matches(password,user.getPasswordHash())){
            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,"新密码与旧密码重复"
            );
        };

        if(!passwordEncoder.matches(recoveryCode,user.getRecoveryCodeHash())){
            throw  new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,"恢复码已经被修改，请联系管理员"
            );
        };
        String[]  recoveryCodeList=userHashUtils.getRecoveryAndHash();
        String newRecoveryCodeHash =recoveryCodeList[0];
        String newReveryCode=recoveryCodeList[1];
        String passwordHash = passwordEncoder.encode(password);
        if(userMapper.UpdateUser(passwordHash,newRecoveryCodeHash,username,user.getRecoveryCodeHash()) == 0){
            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,"修改失败。请稍后重试"
            );
        }
        return new RegisterResponse(username,newReveryCode,null);
    }
}
