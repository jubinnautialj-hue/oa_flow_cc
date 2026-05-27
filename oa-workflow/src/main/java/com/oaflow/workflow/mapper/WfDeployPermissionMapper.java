package com.oaflow.workflow.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.oaflow.workflow.domain.entity.WfDeployPermission;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Delete;

@Mapper
public interface WfDeployPermissionMapper extends BaseMapper<WfDeployPermission> {
    @Delete("DELETE FROM wf_deploy_permission WHERE design_id = #{designId}")
    int deleteByDesignId(@Param("designId") Long designId);
}
