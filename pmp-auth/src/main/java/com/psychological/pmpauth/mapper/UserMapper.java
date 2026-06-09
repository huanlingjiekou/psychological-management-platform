package com.psychological.pmpauth.mapper;

import com.psychological.pmpauth.domain.po.User;
import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import org.apache.ibatis.annotations.Mapper;

/**
 * <p>
 * 用户表 Mapper 接口
 * </p>
 *
 * @author huanlingjiekou
 * @since 2026-05-17
 */
@Mapper
public interface UserMapper extends BaseMapper<User> {

}
