package com.oaflow.system.controller;

import com.oaflow.common.result.R;
import com.oaflow.system.domain.entity.SysMenu;
import com.oaflow.system.service.SysMenuService;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/system/menu")
@RequiredArgsConstructor
public class SysMenuController {

    private final SysMenuService menuService;

    @GetMapping("/list")
    public R<List<SysMenu>> list(
            @RequestParam(required = false) String menuName,
            @RequestParam(required = false) Integer status) {
        return R.ok(menuService.listAll(menuName, status));
    }

    @GetMapping("/tree")
    public R<?> tree(
            @RequestParam(required = false) String menuName,
            @RequestParam(required = false) Integer status) {
        List<SysMenu> menus = menuService.listAll(menuName, status);
        return R.ok(menuService.buildMenuTree(menus));
    }

    @GetMapping("/routers")
    public R<?> getRouters(@RequestHeader("X-User-Id") Long userId) {
        return R.ok(menuService.getRoutersByUserId(userId));
    }

    @GetMapping("/{id}")
    public R<SysMenu> getById(@PathVariable Long id) {
        return R.ok(menuService.getById(id));
    }

    @PostMapping
    public R<?> add(@RequestBody SysMenu menu) {
        menuService.save(menu);
        return R.ok();
    }

    @PutMapping
    public R<?> update(@RequestBody SysMenu menu) {
        menuService.updateById(menu);
        return R.ok();
    }

    @DeleteMapping("/{id}")
    public R<?> delete(@PathVariable Long id) {
        menuService.removeById(id);
        return R.ok();
    }
}
