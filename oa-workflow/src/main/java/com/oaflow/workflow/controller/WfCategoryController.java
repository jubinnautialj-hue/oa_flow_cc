package com.oaflow.workflow.controller;

import com.oaflow.common.result.R;
import com.oaflow.workflow.domain.entity.WfCategory;
import com.oaflow.workflow.service.WfCategoryService;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;
import java.util.List;

@RestController
@RequestMapping("/workflow/category")
@RequiredArgsConstructor
public class WfCategoryController {

    private final WfCategoryService categoryService;

    @GetMapping("/list")
    public R<List<WfCategory>> list() {
        return R.ok(categoryService.list());
    }

    @PostMapping
    public R<?> add(@RequestBody WfCategory category) {
        categoryService.save(category);
        return R.ok();
    }

    @PutMapping
    public R<?> update(@RequestBody WfCategory category) {
        categoryService.updateById(category);
        return R.ok();
    }

    @DeleteMapping("/{id}")
    public R<?> delete(@PathVariable Long id) {
        categoryService.removeById(id);
        return R.ok();
    }
}
