package com.oaflow.workflow.domain.entity;

import com.baomidou.mybatisplus.annotation.*;
import com.oaflow.common.domain.BaseEntity;
import lombok.Data;
import lombok.EqualsAndHashCode;

@Data
@EqualsAndHashCode(callSuper = true)
@TableName("wf_design")
public class WfDesign extends BaseEntity {
    private String name;
    private String categoryId;
    private String icon;
    private String description;
    private String xmlContent;
    private Integer version;
    private Integer status;
    private String deploymentId;
    private String processDefinitionId;
}
