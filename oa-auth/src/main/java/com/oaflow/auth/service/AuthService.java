package com.oaflow.auth.service;

import com.oaflow.common.result.R;

public interface AuthService {
    R<?> login(String username, String password);
    R<?> logout(String token);
    R<?> getUserInfo(Long userId);
    R<?> getPermissions(Long userId);
}
