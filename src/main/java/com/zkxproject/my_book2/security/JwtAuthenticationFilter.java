package com.zkxproject.my_book2.security;

import com.zkxproject.my_book2.service.JwtService;
import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.context.SecurityContext;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.web.filter.OncePerRequestFilter;
import org.springframework.web.server.ResponseStatusException;
import java.io.IOException;
import java.util.List;

public class JwtAuthenticationFilter extends OncePerRequestFilter {
    private final JwtService jwtService;

    public JwtAuthenticationFilter(JwtService jwtService) {
        this.jwtService = jwtService;
    }

    @Override
    protected void doFilterInternal(
            HttpServletRequest request,
            HttpServletResponse response,
            FilterChain filterChain
    ) throws ServletException, IOException{
        String authHeader = request.getHeader("Authorization");

        if(authHeader == null ) {
            filterChain.doFilter(request, response);
            return;
        }

        if(!authHeader.startsWith("Bearer ")) {
            response.sendError(HttpServletResponse.SC_UNAUTHORIZED, "登录凭证格式错误");
            return;
        }

        String token = authHeader.substring(7).trim();
        Long userId;
        try{
            userId = jwtService.getIdFromToken(token);
        } catch(ResponseStatusException e){
            response.sendError(401,"Token无效或已过期");
            return;
        }

        // 创建已认证的用户身份，暂时不分配角色权限
        var authentication = UsernamePasswordAuthenticationToken.authenticated(userId,null, List.of());

        // 把用户身份放入当前请求的安全上下文
        SecurityContext context = SecurityContextHolder.createEmptyContext();

        context.setAuthentication(authentication);
        SecurityContextHolder.setContext(context);

        // 继续执行后续过滤器
        filterChain.doFilter(request, response);

    }
}
