package com.oaflow.system.domain.entity;

import com.baomidou.mybatisplus.annotation.*;
import com.oaflow.common.domain.BaseEntity;
import lombok.Data;
import lombok.EqualsAndHashCode;

@Data
@EqualsAndHashCode(callSuper = true)
@TableName("sys_post")
public class SysPost extends BaseEntity {
    private String postCode;
    private String postName;
    private Integer postSort;
    private Integer status;
    private String remark;
}
