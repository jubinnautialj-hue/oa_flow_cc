package com.oaflow.workflow.service;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.IService;
import com.oaflow.workflow.domain.entity.WfDesign;
import java.util.Map;

public interface WfDesignService extends IService<WfDesign> {
    Page<WfDesign> pageList(Integer pageNum, Integer pageSize, String name, String categoryId, Integer status);
    boolean saveDesign(WfDesign design);
    boolean deploy(Long id);
    Map<String, Object> simulate(Long id);
    String getXml(Long id);
}
