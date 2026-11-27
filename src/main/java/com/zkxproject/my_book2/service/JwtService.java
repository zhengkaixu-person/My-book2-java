package com.zkxproject.my_book2.service;

import io.jsonwebtoken.Claims;
import io.jsonwebtoken.JwtException;
import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.security.Keys;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;

import javax.crypto.SecretKey;
import io.jsonwebtoken.io.Decoders;
import org.springframework.web.server.ResponseStatusException;

import java.time.Instant;
import java.util.Date;

@Service
public class JwtService {
    @Value("${jwt.secret}")
    private String secret;
    @Value("${jwt.expiration-secords}")
    private long exp;

    // 获取本地配置秘钥
    private SecretKey getSigningKey(){
        byte[] keyBytes = Decoders.BASE64.decode(secret);
        return Keys.hmacShaKeyFor(keyBytes);
    }

    // 获取token
    public String getToken(Long id){
        Instant now = Instant.now();

        return Jwts.builder()
                .subject(id.toString())
                .issuedAt(Date.from(now))
                .expiration(Date.from(now.plusSeconds(exp)))
                .signWith(getSigningKey(),Jwts.SIG.HS256)
                .compact();
    }

    // 验证token并且读取id
    public long getIdFromToken(String token){
        try{
            Claims claims = Jwts.parser()
                    .verifyWith(getSigningKey())
                    .sig()
                    .clear()
                    .add(Jwts.SIG.HS256)
                    .and()
                    .build()
                    .parseSignedClaims(token)
                    .getPayload();
            return Long.valueOf(claims.getSubject());
        }catch(JwtException | IllegalArgumentException e){
            throw new ResponseStatusException(
                    HttpStatus.UNAUTHORIZED
                    ,"token无效或已过期"
            );
        }
    }

}
