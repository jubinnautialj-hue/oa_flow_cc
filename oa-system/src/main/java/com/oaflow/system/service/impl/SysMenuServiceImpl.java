package com.oaflow.system.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.oaflow.system.domain.entity.SysMenu;
import com.oaflow.system.mapper.SysMenuMapper;
import com.oaflow.system.service.SysMenuService;
import org.springframework.stereotype.Service;
import java.util.*;
import java.util.stream.Collectors;

@Service
public class SysMenuServiceImpl extends ServiceImpl<SysMenuMapper, SysMenu> implements SysMenuService {

    @Override
    public List<SysMenu> listAll(String menuName, Integer status) {
        LambdaQueryWrapper<SysMenu> wrapper = new LambdaQueryWrapper<>();
        wrapper.like(menuName != null, SysMenu::getMenuName, menuName)
               .eq(status != null, SysMenu::getStatus, status)
               .orderByAsc(SysMenu::getOrderNum);
        return list(wrapper);
    }

    @Override
    public List<Map<String, Object>> buildMenuTree(List<SysMenu> menus) {
        List<Map<String, Object>> tree = new ArrayList<>();
        Set<Long> ids = menus.stream().map(SysMenu::getId).collect(Collectors.toSet());
        for (SysMenu menu : menus) {
            if (!ids.contains(menu.getParentId())) {
                tree.add(buildNode(menu, menus));
            }
        }
        return tree;
    }

    private Map<String, Object> buildNode(SysMenu menu, List<SysMenu> allMenus) {
        Map<String, Object> node = new LinkedHashMap<>();
        node.put("id", menu.getId());
        node.put("label", menu.getMenuName());
        node.put("parentId", menu.getParentId());
        node.put("path", menu.getPath());
        node.put("component", menu.getComponent());
        node.put("perms", menu.getPerms());
        node.put("menuType", menu.getMenuType());
        node.put("visible", menu.getVisible());
        node.put("status", menu.getStatus());
        node.put("icon", menu.getIcon());
        node.put("orderNum", menu.getOrderNum());
        List<Map<String, Object>> children = allMenus.stream()
                .filter(m -> menu.getId().equals(m.getParentId()))
                .map(m -> buildNode(m, allMenus))
                .collect(Collectors.toList());
        if (!children.isEmpty()) {
            node.put("children", children);
        }
        return node;
    }

    @Override
    public List<Map<String, Object>> getRoutersByUserId(Long userId) {
        List<SysMenu> menus = baseMapper.selectMenusByUserId(userId);
        List<SysMenu> dirAndMenus = menus.stream()
                .filter(m -> m.getMenuType() != 2)
                .collect(Collectors.toList());
        return buildRouterTree(dirAndMenus);
    }

    private List<Map<String, Object>> buildRouterTree(List<SysMenu> menus) {
        List<Map<String, Object>> tree = new ArrayList<>();
        Set<Long> ids = menus.stream().map(SysMenu::getId).collect(Collectors.toSet());
        for (SysMenu menu : menus) {
            if (!ids.contains(menu.getParentId())) {
                tree.add(buildRouterNode(menu, menus));
            }
        }
        return tree;
    }

    private Map<String, Object> buildRouterNode(SysMenu menu, List<SysMenu> allMenus) {
        Map<String, Object> router = new LinkedHashMap<>();
        router.put("name", menu.getPath());
        router.put("path", menu.getMenuType() == 0 ? "/" + menu.getPath() : menu.getPath());
        router.put("component", menu.getComponent() != null ? menu.getComponent() : "Layout");
        Map<String, Object> meta = new LinkedHashMap<>();
        meta.put("title", menu.getMenuName());
        meta.put("icon", menu.getIcon());
        meta.put("hidden", menu.getVisible() == 1);
        router.put("meta", meta);
        List<Map<String, Object>> children = allMenus.stream()
                .filter(m -> menu.getId().equals(m.getParentId()))
                .map(m -> buildRouterNode(m, allMenus))
                .collect(Collectors.toList());
        if (!children.isEmpty()) {
            router.put("children", children);
        }
        return router;
    }
}
