package com.oaflow.system.service;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.IService;
import com.oaflow.system.domain.entity.SysUser;
import java.util.List;

public interface SysUserService extends IService<SysUser> {
    Page<SysUser> pageList(Integer pageNum, Integer pageSize, String username, String phone, Integer status, Long deptId);
    boolean addUser(SysUser user, List<Long> roleIds, List<Long> postIds);
    boolean updateUser(SysUser user, List<Long> roleIds, List<Long> postIds);
    boolean deleteUsers(List<Long> userIds);
    boolean resetPassword(Long userId, String password);
    boolean changeStatus(Long userId, Integer status);
}
