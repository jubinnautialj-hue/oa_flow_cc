package com.oaflow.auth.service;

import cn.hutool.crypto.digest.BCrypt;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.oaflow.auth.mapper.SysUserMapper;
import com.oaflow.auth.mapper.SysMenuMapper;
import com.oaflow.common.constants.Constants;
import com.oaflow.common.result.R;
import com.oaflow.common.utils.JwtUtils;
import lombok.RequiredArgsConstructor;
import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.stereotype.Service;

import java.util.*;
import java.util.concurrent.TimeUnit;

@Service
@RequiredArgsConstructor
public class AuthServiceImpl implements AuthService {

    private final SysUserMapper userMapper;
    private final SysMenuMapper menuMapper;
    private final RedisTemplate<String, Object> redisTemplate;

    @Override
    public R<?> login(String username, String password) {
        if (username == null || password == null) {
            return R.fail(400, "用户名和密码不能为空");
        }

        Map<String, Object> user = userMapper.selectUserByUsername(username);
        if (user == null) {
            return R.fail(400, "用户不存在");
        }

        String storedPassword = (String) user.get("password");
        if (!BCrypt.checkpw(password, storedPassword)) {
            return R.fail(400, "密码错误");
        }

        Integer status = (Integer) user.get("status");
        if (status != null && status == 1) {
            return R.fail(400, "账号已被禁用");
        }

        Long userId = ((Number) user.get("id")).longValue();
        String token = JwtUtils.createToken(userId, username);

        redisTemplate.opsForValue().set(
                Constants.REDIS_TOKEN_PREFIX + userId,
                token,
                Constants.TOKEN_EXPIRE_HOURS,
                TimeUnit.HOURS
        );

        Map<String, Object> result = new HashMap<>();
        result.put("token", token);
        result.put("userId", userId);
        result.put("username", username);
        result.put("nickname", user.get("nickname"));
        return R.ok(result);
    }

    @Override
    public R<?> logout(String token) {
        if (token != null && token.startsWith("Bearer ")) {
            token = token.substring(7);
            try {
                Long userId = JwtUtils.getUserId(token);
                redisTemplate.delete(Constants.REDIS_TOKEN_PREFIX + userId);
            } catch (Exception ignored) {}
        }
        return R.ok();
    }

    @Override
    public R<?> getUserInfo(Long userId) {
        Map<String, Object> user = userMapper.selectUserById(userId);
        if (user == null) {
            return R.fail("用户不存在");
        }
        user.remove("password");

        List<String> roles = userMapper.selectRoleKeysByUserId(userId);
        List<String> permissions = menuMapper.selectPermsByUserId(userId);

        Map<String, Object> result = new HashMap<>();
        result.put("user", user);
        result.put("roles", roles);
        result.put("permissions", permissions);
        return R.ok(result);
    }

    @Override
    public R<?> getPermissions(Long userId) {
        List<String> permissions = menuMapper.selectPermsByUserId(userId);
        return R.ok(permissions);
    }
}
