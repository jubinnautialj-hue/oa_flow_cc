package com.oaflow.system.controller;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.oaflow.common.result.R;
import com.oaflow.system.domain.entity.SysPost;
import com.oaflow.system.service.SysPostService;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;
import java.util.List;

@RestController
@RequestMapping("/system/post")
@RequiredArgsConstructor
public class SysPostController {

    private final SysPostService postService;

    @GetMapping("/list")
    public R<Page<SysPost>> list(
            @RequestParam(defaultValue = "1") Integer pageNum,
            @RequestParam(defaultValue = "10") Integer pageSize,
            @RequestParam(required = false) String postName,
            @RequestParam(required = false) Integer status) {
        return R.ok(postService.pageList(pageNum, pageSize, postName, status));
    }

    @GetMapping("/all")
    public R<List<SysPost>> all() {
        return R.ok(postService.list());
    }

    @GetMapping("/{id}")
    public R<SysPost> getById(@PathVariable Long id) {
        return R.ok(postService.getById(id));
    }

    @PostMapping
    public R<?> add(@RequestBody SysPost post) {
        postService.save(post);
        return R.ok();
    }

    @PutMapping
    public R<?> update(@RequestBody SysPost post) {
        postService.updateById(post);
        return R.ok();
    }

    @DeleteMapping("/{ids}")
    public R<?> delete(@PathVariable List<Long> ids) {
        postService.removeByIds(ids);
        return R.ok();
    }
}
