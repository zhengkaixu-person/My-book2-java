package com.zkxproject.my_book2.config;

import com.zkxproject.my_book2.security.JwtAuthenticationFilter;
import com.zkxproject.my_book2.service.JwtService;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.http.HttpMethod;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configurers.AbstractHttpConfigurer;
import org.springframework.security.config.http.SessionCreationPolicy;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.security.web.authentication.UsernamePasswordAuthenticationFilter;

@Configuration
public class SecurityConfig {

    @Value("${security.public-post-paths}")
    private String[] publicPostPaths;

    @Value("${security.public-get-paths}")
    private String[] publicGetPaths;

    @Bean
    public SecurityFilterChain securityFilterChain(
            HttpSecurity http,
            JwtService jwtService) throws Exception {

        http
                .csrf(AbstractHttpConfigurer::disable)
                .formLogin(AbstractHttpConfigurer::disable)
                .httpBasic(AbstractHttpConfigurer::disable)

                .sessionManagement(session -> session
                        .sessionCreationPolicy(
                                SessionCreationPolicy.STATELESS))

                .authorizeHttpRequests(auth -> auth
                        .requestMatchers(
                                HttpMethod.POST,
                                publicPostPaths
                        ).permitAll()
                        .requestMatchers(
                                HttpMethod.GET,
                                publicGetPaths
                        ).permitAll()
                        .anyRequest().authenticated())

                .exceptionHandling(errors -> errors
                        .authenticationEntryPoint((request, response, e) ->
                                response.sendError(401, "请先登录"))
                        .accessDeniedHandler((request, response, e) ->
                                response.sendError(403, "没有访问权限")));

        http.addFilterBefore(
                new JwtAuthenticationFilter(jwtService),
                UsernamePasswordAuthenticationFilter.class
        );
        return http.build();
    }
}