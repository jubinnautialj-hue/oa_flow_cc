package com.oaflow.workflow.domain.entity;

import com.baomidou.mybatisplus.annotation.*;
import lombok.Data;
import java.io.Serializable;

@Data
@TableName("wf_deploy_permission")
public class WfDeployPermission implements Serializable {
    @TableId(type = IdType.ASSIGN_ID)
    private Long id;
    private Long designId;
    private Long roleId;
    private Long userId;
    private Long deptId;
}
