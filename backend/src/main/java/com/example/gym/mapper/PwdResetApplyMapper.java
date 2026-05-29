package com.example.gym.mapper;

import com.example.gym.entity.PwdResetApply;
import org.apache.ibatis.annotations.*;

import java.util.List;

@Mapper
public interface PwdResetApplyMapper {

    // 插入一条新的申请记录
    @Insert("INSERT INTO gym_pwd_reset_apply(account, status) VALUES(#{account}, 0)")
    int insertApply(PwdResetApply apply);

    // 查询所有申请记录 (支持按状态过滤)
    @Select("<script>" +
            "SELECT * FROM gym_pwd_reset_apply " +
            "<where>" +
            "<if test='status != null'> AND status = #{status} </if>" +
            "</where>" +
            "ORDER BY create_time DESC" +
            "</script>")
    List<PwdResetApply> selectList(@Param("status") Integer status);

    // 更新申请状态
    @Update("UPDATE gym_pwd_reset_apply SET status = #{status} WHERE id = #{id}")
    int updateStatus(@Param("id") Long id, @Param("status") Integer status);
}