package com.oaflow.system.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.oaflow.system.domain.entity.SysDept;
import com.oaflow.system.mapper.SysDeptMapper;
import com.oaflow.system.service.SysDeptService;
import org.springframework.stereotype.Service;
import java.util.*;
import java.util.stream.Collectors;

@Service
public class SysDeptServiceImpl extends ServiceImpl<SysDeptMapper, SysDept> implements SysDeptService {

    @Override
    public List<Map<String, Object>> deptTree(String deptName, Integer status) {
        LambdaQueryWrapper<SysDept> wrapper = new LambdaQueryWrapper<>();
        wrapper.like(deptName != null, SysDept::getDeptName, deptName)
               .eq(status != null, SysDept::getStatus, status)
               .orderByAsc(SysDept::getOrderNum);
        List<SysDept> depts = list(wrapper);
        return buildTree(depts);
    }

    private List<Map<String, Object>> buildTree(List<SysDept> depts) {
        List<Map<String, Object>> tree = new ArrayList<>();
        Set<Long> ids = depts.stream().map(SysDept::getId).collect(Collectors.toSet());
        for (SysDept dept : depts) {
            if (!ids.contains(dept.getParentId())) {
                tree.add(buildNode(dept, depts));
            }
        }
        return tree;
    }

    private Map<String, Object> buildNode(SysDept dept, List<SysDept> allDepts) {
        Map<String, Object> node = new LinkedHashMap<>();
        node.put("id", dept.getId());
        node.put("label", dept.getDeptName());
        node.put("parentId", dept.getParentId());
        node.put("leader", dept.getLeader());
        node.put("phone", dept.getPhone());
        node.put("email", dept.getEmail());
        node.put("status", dept.getStatus());
        node.put("orderNum", dept.getOrderNum());
        List<Map<String, Object>> children = allDepts.stream()
                .filter(d -> dept.getId().equals(d.getParentId()))
                .map(d -> buildNode(d, allDepts))
                .collect(Collectors.toList());
        if (!children.isEmpty()) {
            node.put("children", children);
        }
        return node;
    }
}
