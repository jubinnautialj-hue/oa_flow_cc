package com.oaflow.system.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.oaflow.system.domain.entity.SysDept;
import java.util.List;
import java.util.Map;

public interface SysDeptService extends IService<SysDept> {
    List<Map<String, Object>> deptTree(String deptName, Integer status);
}
