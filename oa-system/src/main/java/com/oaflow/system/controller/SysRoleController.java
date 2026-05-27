package com.oaflow.system.controller;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.oaflow.common.result.R;
import com.oaflow.system.domain.entity.SysRole;
import com.oaflow.system.service.SysRoleService;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/system/role")
@RequiredArgsConstructor
public class SysRoleController {

    private final SysRoleService roleService;

    @GetMapping("/list")
    public R<Page<SysRole>> list(
            @RequestParam(defaultValue = "1") Integer pageNum,
            @RequestParam(defaultValue = "10") Integer pageSize,
            @RequestParam(required = false) String roleName,
            @RequestParam(required = false) String roleKey,
            @RequestParam(required = false) Integer status) {
        return R.ok(roleService.pageList(pageNum, pageSize, roleName, roleKey, status));
    }

    @GetMapping("/all")
    public R<List<SysRole>> all() {
        return R.ok(roleService.list());
    }

    @GetMapping("/{id}")
    public R<SysRole> getById(@PathVariable Long id) {
        return R.ok(roleService.getById(id));
    }

    @GetMapping("/menuIds/{roleId}")
    public R<List<Long>> getMenuIds(@PathVariable Long roleId) {
        return R.ok(roleService.getMenuIdsByRoleId(roleId));
    }

    @PostMapping
    public R<?> add(@RequestBody Map<String, Object> params) {
        SysRole role = new SysRole();
        role.setRoleName((String) params.get("roleName"));
        role.setRoleKey((String) params.get("roleKey"));
        role.setRoleSort(params.get("roleSort") != null ? ((Number) params.get("roleSort")).intValue() : 0);
        role.setStatus(params.get("status") != null ? ((Number) params.get("status")).intValue() : 0);
        role.setRemark((String) params.get("remark"));
        List<Long> menuIds = params.get("menuIds") != null ? ((List<Number>) params.get("menuIds")).stream().map(Number::longValue).toList() : null;
        roleService.addRole(role, menuIds);
        return R.ok();
    }

    @PutMapping
    public R<?> update(@RequestBody Map<String, Object> params) {
        SysRole role = new SysRole();
        role.setId(((Number) params.get("id")).longValue());
        role.setRoleName((String) params.get("roleName"));
        role.setRoleKey((String) params.get("roleKey"));
        role.setRoleSort(params.get("roleSort") != null ? ((Number) params.get("roleSort")).intValue() : 0);
        role.setStatus(params.get("status") != null ? ((Number) params.get("status")).intValue() : null);
        role.setRemark((String) params.get("remark"));
        List<Long> menuIds = params.get("menuIds") != null ? ((List<Number>) params.get("menuIds")).stream().map(Number::longValue).toList() : null;
        roleService.updateRole(role, menuIds);
        return R.ok();
    }

    @DeleteMapping("/{ids}")
    public R<?> delete(@PathVariable List<Long> ids) {
        roleService.deleteRoles(ids);
        return R.ok();
    }
}
