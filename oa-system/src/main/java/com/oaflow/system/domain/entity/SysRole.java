package com.oaflow.system.domain.entity;

import com.baomidou.mybatisplus.annotation.*;
import com.oaflow.common.domain.BaseEntity;
import lombok.Data;
import lombok.EqualsAndHashCode;

@Data
@EqualsAndHashCode(callSuper = true)
@TableName("sys_role")
public class SysRole extends BaseEntity {
    private String roleName;
    private String roleKey;
    private Integer roleSort;
    private Integer status;
    private String remark;
}
