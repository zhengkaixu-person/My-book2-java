package com.zkxproject.my_book2.controller;

import com.zkxproject.my_book2.common.ApiResponse;
import com.zkxproject.my_book2.dto.*;
import com.zkxproject.my_book2.entity.Users;
import com.zkxproject.my_book2.service.JwtService;
import com.zkxproject.my_book2.service.UserService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.http.HttpStatus;
import org.springframework.security.core.parameters.P;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.server.ResponseStatusException;

import java.util.Map;

@Tag(name="用户与认证",description = "注册、登录、获取用户信息、以及密码管理")
@RestController
@RequestMapping("/users")
public class UserController {
    private final UserService userService;
    private final JwtService jwtService;

    public UserController(UserService userService, JwtService jwtService) {
        this.userService = userService;
        this.jwtService = jwtService;
    }

    @Operation(
            summary="验证用户是否存在",
            description = "验证用户是否存在"
    )
    @GetMapping("/exists")
    public ApiResponse exists(@RequestParam("username") String username){
            Boolean isNot = userService.findByUsername(username) != null;
       return ApiResponse.success("itNot:" + isNot);
    }

    @Operation(
            summary = "用户注册",
            description = "用户注册系统数据"
    )
    @PostMapping("/addUser")
    public ApiResponse addUser(@RequestBody RegisterRequest registerRequest){
        RegisterResponse registerResponse = userService.register(registerRequest);
        return ApiResponse.success(registerResponse);
    }

    // 用户登录
    @Operation(
            summary = "用户登录",
            description = "用户登录接口"
    )
    @PostMapping("/login")
    public ApiResponse login(@RequestBody LoginRequest loginRequest){
        LoginResponse loginResponse = userService.login(loginRequest);
        return ApiResponse.success(loginResponse);
    };

    // 测试token是否生效
    @Operation(
            summary = "token验证",
            description = "测试接口token"
    )
    @GetMapping("/testToken")
    public ApiResponse<Long> testToken(
            @RequestHeader(value="Authorization",required = false)
            String token
    ){
        if(token == null||!token.startsWith("Bearer ")){
            throw new ResponseStatusException(
                    HttpStatus.UNAUTHORIZED,"请提供登录Token"
            );
        }
        String t = token.substring(7).trim();
        Long userId = jwtService.getIdFromToken(t);
        return ApiResponse.success(userId);

    }

    // 通过token获取用户信息
    @Operation(
            summary = "token获取用户信息",
            description = "token获取用户信息"
    )
    @PostMapping("/getUser")
    public ApiResponse<UserSeachResponse> findUserByToken(
            @RequestHeader(value="Authorization",required = true)
            String token
    ){
        token = token.substring(7);
        return ApiResponse.success(userService.findByToken(token));
    }

    // 验证用户名和校验码
    @Operation(
            summary="校验恢复码",
            description = "校验用户恢复码"
    )
    @PostMapping("/checkRecovery")
    private ApiResponse<Boolean> checkRecovery(
            @RequestBody Map<String,String> body
    ){
        String username = body.get("username");
        String recoveryCode = body.get("recoveryCode");
        Boolean isNot = userService.checkRecoveryCode(username,recoveryCode);
        return ApiResponse.success(isNot);
    }

    // 修改用户密码
    @Operation(
            summary = "修改用户密码",
            description = "修改用户密码"
    )
    @PostMapping("/changePassword")
    private ApiResponse<RegisterResponse> changePassword(
            @RequestBody Map<String,String> body
    ){
        String username = body.get("username");
        String password = body.get("password");
        String recoveryCode = body.get("recoveryCode");
        RegisterResponse registerResponse = userService.changePassword(username,password,recoveryCode);
        return ApiResponse.success(registerResponse);
    };
    @GetMapping("/checkUserType")
    private ApiResponse<String> checkUserType(){
        return ApiResponse.success("憨批");
    };
}
