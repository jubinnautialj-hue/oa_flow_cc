package com.oaflow.auth.mapper;

import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Select;
import java.util.List;
import java.util.Map;

@Mapper
public interface SysUserMapper {

    @Select("SELECT id, username, nickname, password, status, dept_id FROM sys_user WHERE username = #{username} AND deleted = 0")
    Map<String, Object> selectUserByUsername(@Param("username") String username);

    @Select("SELECT id, username, nickname, email, phone, avatar, status, dept_id, create_time FROM sys_user WHERE id = #{userId} AND deleted = 0")
    Map<String, Object> selectUserById(@Param("userId") Long userId);

    @Select("SELECT r.role_key FROM sys_role r INNER JOIN sys_user_role ur ON r.id = ur.role_id WHERE ur.user_id = #{userId} AND r.deleted = 0 AND r.status = 0")
    List<String> selectRoleKeysByUserId(@Param("userId") Long userId);
}
