package com.oaflow.system.service;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.IService;
import com.oaflow.system.domain.entity.SysRole;
import java.util.List;

public interface SysRoleService extends IService<SysRole> {
    Page<SysRole> pageList(Integer pageNum, Integer pageSize, String roleName, String roleKey, Integer status);
    boolean addRole(SysRole role, List<Long> menuIds);
    boolean updateRole(SysRole role, List<Long> menuIds);
    boolean deleteRoles(List<Long> roleIds);
    List<Long> getMenuIdsByRoleId(Long roleId);
}
