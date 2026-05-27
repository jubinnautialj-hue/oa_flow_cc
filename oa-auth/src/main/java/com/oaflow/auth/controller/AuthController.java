package com.oaflow.auth.controller;

import com.oaflow.auth.service.AuthService;
import com.oaflow.common.result.R;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;
import java.util.Map;

@RestController
@RequestMapping("/auth")
@RequiredArgsConstructor
public class AuthController {

    private final AuthService authService;

    @PostMapping("/login")
    public R<?> login(@RequestBody Map<String, String> params) {
        String username = params.get("username");
        String password = params.get("password");
        return authService.login(username, password);
    }

    @PostMapping("/logout")
    public R<?> logout(@RequestHeader(value = "Authorization", required = false) String token) {
        return authService.logout(token);
    }

    @GetMapping("/info")
    public R<?> getUserInfo(@RequestHeader("X-User-Id") Long userId) {
        return authService.getUserInfo(userId);
    }

    @GetMapping("/permissions")
    public R<?> getPermissions(@RequestHeader("X-User-Id") Long userId) {
        return authService.getPermissions(userId);
    }
}
