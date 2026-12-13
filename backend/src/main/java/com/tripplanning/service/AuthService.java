package com.tripplanning.service;

import com.tripplanning.auth.AuthContext;
import com.tripplanning.dto.LoginRequest;
import com.tripplanning.dto.UserProfile;
import com.tripplanning.entity.User;
import com.tripplanning.mapper.UserMapper;
import java.nio.charset.StandardCharsets;
import org.springframework.http.HttpStatus;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;

@Service
public class AuthService {

    private final UserMapper userMapper;
    private final AuthContext authContext;
    private final PasswordEncoder passwordEncoder;
    private final String missingUserHash;

    public AuthService(UserMapper userMapper, AuthContext authContext, PasswordEncoder passwordEncoder) {
        this.userMapper = userMapper;
        this.authContext = authContext;
        this.passwordEncoder = passwordEncoder;
        this.missingUserHash = passwordEncoder.encode("unused-login-timing-placeholder");
    }

    public UserProfile login(LoginRequest credentials) {
        String password = credentials.password();
        if (password.getBytes(StandardCharsets.UTF_8).length > 72) {
            throw invalidCredentials();
        }

        User user = userMapper.findByUsername(credentials.username());
        String hash = user == null ? missingUserHash : user.passwordHash();
        boolean matches = passwordEncoder.matches(password, hash);
        if (user == null || !user.isActive() || !matches) {
            throw invalidCredentials();
        }

        authContext.startSession(user.userId());
        return UserProfile.from(user);
    }

    private ResponseStatusException invalidCredentials() {
        return new ResponseStatusException(HttpStatus.UNAUTHORIZED, "用户名或密码错误");
    }
}
