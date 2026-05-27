package com.oaflow.workflow.service.impl;

import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.oaflow.workflow.domain.entity.WfCategory;
import com.oaflow.workflow.mapper.WfCategoryMapper;
import com.oaflow.workflow.service.WfCategoryService;
import org.springframework.stereotype.Service;

@Service
public class WfCategoryServiceImpl extends ServiceImpl<WfCategoryMapper, WfCategory> implements WfCategoryService {
}
