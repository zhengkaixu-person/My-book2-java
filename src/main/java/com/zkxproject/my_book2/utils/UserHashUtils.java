package com.zkxproject.my_book2.utils;

import org.springframework.http.HttpStatus;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;
import org.springframework.web.server.ResponseStatusException;

import java.nio.charset.StandardCharsets;
import java.security.SecureRandom;
import java.util.Base64;

@Component
public class UserHashUtils {
    private PasswordEncoder passwordEncoder;

    public UserHashUtils(PasswordEncoder passwordEncoder) {
        this.passwordEncoder = passwordEncoder;
    }

    // 获取恢复码和恢复哈希码
    public String[] getRecoveryAndHash (){
        byte[] randomBytes = new byte[24];
        new SecureRandom().nextBytes(randomBytes);

        String recoveryCode = Base64.getEncoder().encodeToString(randomBytes);
        String recoveryCodeHash = passwordEncoder.encode(recoveryCode);
        return new String[]{recoveryCodeHash, recoveryCode};
    }

}
