package com.oaflow.workflow.controller;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.oaflow.common.result.R;
import com.oaflow.workflow.domain.entity.WfDesign;
import com.oaflow.workflow.domain.entity.WfDeployPermission;
import com.oaflow.workflow.mapper.WfDeployPermissionMapper;
import com.oaflow.workflow.service.WfDesignService;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/workflow/design")
@RequiredArgsConstructor
public class WfDesignController {

    private final WfDesignService designService;
    private final WfDeployPermissionMapper permissionMapper;

    @GetMapping("/list")
    public R<Page<WfDesign>> list(
            @RequestParam(defaultValue = "1") Integer pageNum,
            @RequestParam(defaultValue = "10") Integer pageSize,
            @RequestParam(required = false) String name,
            @RequestParam(required = false) String categoryId,
            @RequestParam(required = false) Integer status) {
        return R.ok(designService.pageList(pageNum, pageSize, name, categoryId, status));
    }

    @GetMapping("/{id}")
    public R<WfDesign> getById(@PathVariable Long id) {
        return R.ok(designService.getById(id));
    }

    @PostMapping("/save")
    public R<?> save(@RequestBody WfDesign design) {
        designService.saveDesign(design);
        return R.ok(design);
    }

    @PostMapping("/deploy/{id}")
    public R<?> deploy(@PathVariable Long id) {
        designService.deploy(id);
        return R.ok();
    }

    @GetMapping("/simulate/{id}")
    public R<?> simulate(@PathVariable Long id) {
        return R.ok(designService.simulate(id));
    }

    @GetMapping("/xml/{id}")
    public R<String> getXml(@PathVariable Long id) {
        return R.ok(designService.getXml(id));
    }

    @PostMapping("/importXml")
    public R<?> importXml(@RequestBody Map<String, String> params) {
        WfDesign design = new WfDesign();
        design.setName(params.get("name"));
        design.setCategoryId(params.get("categoryId"));
        design.setXmlContent(params.get("xmlContent"));
        design.setDescription(params.get("description"));
        designService.saveDesign(design);
        return R.ok(design);
    }

    @DeleteMapping("/{ids}")
    public R<?> delete(@PathVariable List<Long> ids) {
        designService.removeByIds(ids);
        return R.ok();
    }

    @PostMapping("/permission")
    public R<?> savePermission(@RequestBody Map<String, Object> params) {
        Long designId = ((Number) params.get("designId")).longValue();
        permissionMapper.deleteByDesignId(designId);

        List<Map<String, Object>> permissions = (List<Map<String, Object>>) params.get("permissions");
        if (permissions != null) {
            for (Map<String, Object> perm : permissions) {
                WfDeployPermission permission = new WfDeployPermission();
                permission.setDesignId(designId);
                if (perm.get("roleId") != null) {
                    permission.setRoleId(((Number) perm.get("roleId")).longValue());
                }
                if (perm.get("userId") != null) {
                    permission.setUserId(((Number) perm.get("userId")).longValue());
                }
                if (perm.get("deptId") != null) {
                    permission.setDeptId(((Number) perm.get("deptId")).longValue());
                }
                permissionMapper.insert(permission);
            }
        }
        return R.ok();
    }

    @GetMapping("/permission/{designId}")
    public R<?> getPermissions(@PathVariable Long designId) {
        return R.ok(permissionMapper.selectList(
                new com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper<WfDeployPermission>()
                        .eq(WfDeployPermission::getDesignId, designId)));
    }
}
