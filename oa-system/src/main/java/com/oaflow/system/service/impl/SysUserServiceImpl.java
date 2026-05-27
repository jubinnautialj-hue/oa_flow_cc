package com.oaflow.system.service.impl;

import cn.hutool.crypto.digest.BCrypt;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.oaflow.common.exception.BusinessException;
import com.oaflow.system.domain.entity.SysUser;
import com.oaflow.system.mapper.SysUserMapper;
import com.oaflow.system.service.SysUserService;
import lombok.RequiredArgsConstructor;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import java.util.List;

@Service
@RequiredArgsConstructor
public class SysUserServiceImpl extends ServiceImpl<SysUserMapper, SysUser> implements SysUserService {

    private final JdbcTemplate jdbcTemplate;

    @Override
    public Page<SysUser> pageList(Integer pageNum, Integer pageSize, String username, String phone, Integer status, Long deptId) {
        LambdaQueryWrapper<SysUser> wrapper = new LambdaQueryWrapper<>();
        wrapper.like(username != null, SysUser::getUsername, username)
               .like(phone != null, SysUser::getPhone, phone)
               .eq(status != null, SysUser::getStatus, status)
               .eq(deptId != null, SysUser::getDeptId, deptId)
               .orderByDesc(SysUser::getCreateTime);
        return page(new Page<>(pageNum, pageSize), wrapper);
    }

    @Override
    @Transactional
    public boolean addUser(SysUser user, List<Long> roleIds, List<Long> postIds) {
        long count = count(new LambdaQueryWrapper<SysUser>().eq(SysUser::getUsername, user.getUsername()));
        if (count > 0) {
            throw new BusinessException("用户名已存在");
        }
        user.setPassword(BCrypt.hashpw(user.getPassword()));
        save(user);
        if (roleIds != null && !roleIds.isEmpty()) {
            for (Long roleId : roleIds) {
                jdbcTemplate.update("INSERT INTO sys_user_role (user_id, role_id) VALUES (?, ?)", user.getId(), roleId);
            }
        }
        if (postIds != null && !postIds.isEmpty()) {
            for (Long postId : postIds) {
                jdbcTemplate.update("INSERT INTO sys_user_post (user_id, post_id) VALUES (?, ?)", user.getId(), postId);
            }
        }
        return true;
    }

    @Override
    @Transactional
    public boolean updateUser(SysUser user, List<Long> roleIds, List<Long> postIds) {
        user.setPassword(null);
        updateById(user);
        jdbcTemplate.update("DELETE FROM sys_user_role WHERE user_id = ?", user.getId());
        jdbcTemplate.update("DELETE FROM sys_user_post WHERE user_id = ?", user.getId());
        if (roleIds != null && !roleIds.isEmpty()) {
            for (Long roleId : roleIds) {
                jdbcTemplate.update("INSERT INTO sys_user_role (user_id, role_id) VALUES (?, ?)", user.getId(), roleId);
            }
        }
        if (postIds != null && !postIds.isEmpty()) {
            for (Long postId : postIds) {
                jdbcTemplate.update("INSERT INTO sys_user_post (user_id, post_id) VALUES (?, ?)", user.getId(), postId);
            }
        }
        return true;
    }

    @Override
    @Transactional
    public boolean deleteUsers(List<Long> userIds) {
        removeByIds(userIds);
        for (Long userId : userIds) {
            jdbcTemplate.update("DELETE FROM sys_user_role WHERE user_id = ?", userId);
            jdbcTemplate.update("DELETE FROM sys_user_post WHERE user_id = ?", userId);
        }
        return true;
    }

    @Override
    public boolean resetPassword(Long userId, String password) {
        SysUser user = new SysUser();
        user.setId(userId);
        user.setPassword(BCrypt.hashpw(password));
        return updateById(user);
    }

    @Override
    public boolean changeStatus(Long userId, Integer status) {
        SysUser user = new SysUser();
        user.setId(userId);
        user.setStatus(status);
        return updateById(user);
    }
}
