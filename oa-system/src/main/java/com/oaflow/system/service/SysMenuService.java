package com.oaflow.system.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.oaflow.system.domain.entity.SysMenu;
import java.util.List;
import java.util.Map;

public interface SysMenuService extends IService<SysMenu> {
    List<SysMenu> listAll(String menuName, Integer status);
    List<Map<String, Object>> buildMenuTree(List<SysMenu> menus);
    List<Map<String, Object>> getRoutersByUserId(Long userId);
}
