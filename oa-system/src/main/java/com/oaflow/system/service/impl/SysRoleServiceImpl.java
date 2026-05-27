package com.oaflow.system.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.oaflow.system.domain.entity.SysRole;
import com.oaflow.system.mapper.SysMenuMapper;
import com.oaflow.system.mapper.SysRoleMapper;
import com.oaflow.system.service.SysRoleService;
import lombok.RequiredArgsConstructor;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import java.util.List;

@Service
@RequiredArgsConstructor
public class SysRoleServiceImpl extends ServiceImpl<SysRoleMapper, SysRole> implements SysRoleService {

    private final JdbcTemplate jdbcTemplate;
    private final SysMenuMapper menuMapper;

    @Override
    public Page<SysRole> pageList(Integer pageNum, Integer pageSize, String roleName, String roleKey, Integer status) {
        LambdaQueryWrapper<SysRole> wrapper = new LambdaQueryWrapper<>();
        wrapper.like(roleName != null, SysRole::getRoleName, roleName)
               .like(roleKey != null, SysRole::getRoleKey, roleKey)
               .eq(status != null, SysRole::getStatus, status)
               .orderByAsc(SysRole::getRoleSort);
        return page(new Page<>(pageNum, pageSize), wrapper);
    }

    @Override
    @Transactional
    public boolean addRole(SysRole role, List<Long> menuIds) {
        save(role);
        if (menuIds != null && !menuIds.isEmpty()) {
            for (Long menuId : menuIds) {
                jdbcTemplate.update("INSERT INTO sys_role_menu (role_id, menu_id) VALUES (?, ?)", role.getId(), menuId);
            }
        }
        return true;
    }

    @Override
    @Transactional
    public boolean updateRole(SysRole role, List<Long> menuIds) {
        updateById(role);
        jdbcTemplate.update("DELETE FROM sys_role_menu WHERE role_id = ?", role.getId());
        if (menuIds != null && !menuIds.isEmpty()) {
            for (Long menuId : menuIds) {
                jdbcTemplate.update("INSERT INTO sys_role_menu (role_id, menu_id) VALUES (?, ?)", role.getId(), menuId);
            }
        }
        return true;
    }

    @Override
    @Transactional
    public boolean deleteRoles(List<Long> roleIds) {
        removeByIds(roleIds);
        for (Long roleId : roleIds) {
            jdbcTemplate.update("DELETE FROM sys_role_menu WHERE role_id = ?", roleId);
        }
        return true;
    }

    @Override
    public List<Long> getMenuIdsByRoleId(Long roleId) {
        return menuMapper.selectMenuIdsByRoleId(roleId);
    }
}
