package com.oaflow.system.domain.entity;

import com.baomidou.mybatisplus.annotation.*;
import com.oaflow.common.domain.BaseEntity;
import lombok.Data;
import lombok.EqualsAndHashCode;

@Data
@EqualsAndHashCode(callSuper = true)
@TableName("sys_menu")
public class SysMenu extends BaseEntity {
    private String menuName;
    private Long parentId;
    private Integer orderNum;
    private String path;
    private String component;
    private String perms;
    private Integer menuType;
    private Integer visible;
    private Integer status;
    private String icon;
    private String remark;
}
