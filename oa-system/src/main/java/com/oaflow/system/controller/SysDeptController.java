package com.oaflow.system.controller;

import com.oaflow.common.result.R;
import com.oaflow.system.domain.entity.SysDept;
import com.oaflow.system.service.SysDeptService;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/system/dept")
@RequiredArgsConstructor
public class SysDeptController {

    private final SysDeptService deptService;

    @GetMapping("/tree")
    public R<?> tree(
            @RequestParam(required = false) String deptName,
            @RequestParam(required = false) Integer status) {
        return R.ok(deptService.deptTree(deptName, status));
    }

    @GetMapping("/{id}")
    public R<SysDept> getById(@PathVariable Long id) {
        return R.ok(deptService.getById(id));
    }

    @PostMapping
    public R<?> add(@RequestBody SysDept dept) {
        deptService.save(dept);
        return R.ok();
    }

    @PutMapping
    public R<?> update(@RequestBody SysDept dept) {
        deptService.updateById(dept);
        return R.ok();
    }

    @DeleteMapping("/{id}")
    public R<?> delete(@PathVariable Long id) {
        deptService.removeById(id);
        return R.ok();
    }
}
