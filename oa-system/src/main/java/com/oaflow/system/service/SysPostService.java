package com.oaflow.system.service;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.IService;
import com.oaflow.system.domain.entity.SysPost;

public interface SysPostService extends IService<SysPost> {
    Page<SysPost> pageList(Integer pageNum, Integer pageSize, String postName, Integer status);
}
