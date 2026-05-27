package com.oaflow.system.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.oaflow.system.domain.entity.SysPost;
import com.oaflow.system.mapper.SysPostMapper;
import com.oaflow.system.service.SysPostService;
import org.springframework.stereotype.Service;

@Service
public class SysPostServiceImpl extends ServiceImpl<SysPostMapper, SysPost> implements SysPostService {

    @Override
    public Page<SysPost> pageList(Integer pageNum, Integer pageSize, String postName, Integer status) {
        LambdaQueryWrapper<SysPost> wrapper = new LambdaQueryWrapper<>();
        wrapper.like(postName != null, SysPost::getPostName, postName)
               .eq(status != null, SysPost::getStatus, status)
               .orderByAsc(SysPost::getPostSort);
        return page(new Page<>(pageNum, pageSize), wrapper);
    }
}
