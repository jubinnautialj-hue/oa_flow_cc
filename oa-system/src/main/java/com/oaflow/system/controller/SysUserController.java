package com.oaflow.system.controller;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.oaflow.common.result.R;
import com.oaflow.system.domain.entity.SysUser;
import com.oaflow.system.service.SysUserService;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/system/user")
@RequiredArgsConstructor
public class SysUserController {

    private final SysUserService userService;

    @GetMapping("/list")
    public R<Page<SysUser>> list(
            @RequestParam(defaultValue = "1") Integer pageNum,
            @RequestParam(defaultValue = "10") Integer pageSize,
            @RequestParam(required = false) String username,
            @RequestParam(required = false) String phone,
            @RequestParam(required = false) Integer status,
            @RequestParam(required = false) Long deptId) {
        return R.ok(userService.pageList(pageNum, pageSize, username, phone, status, deptId));
    }

    @GetMapping("/{id}")
    public R<SysUser> getById(@PathVariable Long id) {
        return R.ok(userService.getById(id));
    }

    @PostMapping
    public R<?> add(@RequestBody Map<String, Object> params) {
        SysUser user = new SysUser();
        user.setUsername((String) params.get("username"));
        user.setPassword((String) params.get("password"));
        user.setNickname((String) params.get("nickname"));
        user.setEmail((String) params.get("email"));
        user.setPhone((String) params.get("phone"));
        user.setSex(params.get("sex") != null ? ((Number) params.get("sex")).intValue() : null);
        user.setStatus(params.get("status") != null ? ((Number) params.get("status")).intValue() : 0);
        user.setDeptId(params.get("deptId") != null ? ((Number) params.get("deptId")).longValue() : null);
        List<Long> roleIds = params.get("roleIds") != null ? ((List<Number>) params.get("roleIds")).stream().map(Number::longValue).toList() : null;
        List<Long> postIds = params.get("postIds") != null ? ((List<Number>) params.get("postIds")).stream().map(Number::longValue).toList() : null;
        userService.addUser(user, roleIds, postIds);
        return R.ok();
    }

    @PutMapping
    public R<?> update(@RequestBody Map<String, Object> params) {
        SysUser user = new SysUser();
        user.setId(((Number) params.get("id")).longValue());
        user.setNickname((String) params.get("nickname"));
        user.setEmail((String) params.get("email"));
        user.setPhone((String) params.get("phone"));
        user.setSex(params.get("sex") != null ? ((Number) params.get("sex")).intValue() : null);
        user.setStatus(params.get("status") != null ? ((Number) params.get("status")).intValue() : null);
        user.setDeptId(params.get("deptId") != null ? ((Number) params.get("deptId")).longValue() : null);
        List<Long> roleIds = params.get("roleIds") != null ? ((List<Number>) params.get("roleIds")).stream().map(Number::longValue).toList() : null;
        List<Long> postIds = params.get("postIds") != null ? ((List<Number>) params.get("postIds")).stream().map(Number::longValue).toList() : null;
        userService.updateUser(user, roleIds, postIds);
        return R.ok();
    }

    @DeleteMapping("/{ids}")
    public R<?> delete(@PathVariable List<Long> ids) {
        userService.deleteUsers(ids);
        return R.ok();
    }

    @PutMapping("/resetPwd")
    public R<?> resetPassword(@RequestBody Map<String, Object> params) {
        Long userId = ((Number) params.get("userId")).longValue();
        String password = (String) params.get("password");
        userService.resetPassword(userId, password);
        return R.ok();
    }

    @PutMapping("/changeStatus")
    public R<?> changeStatus(@RequestBody Map<String, Object> params) {
        Long userId = ((Number) params.get("userId")).longValue();
        Integer status = ((Number) params.get("status")).intValue();
        userService.changeStatus(userId, status);
        return R.ok();
    }
}
