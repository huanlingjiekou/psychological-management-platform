package com.psychological.pmpmessageinbottles.mapper;

import com.psychological.pmpmessageinbottles.domain.po.BottleAuditLog;

import org.apache.ibatis.annotations.Mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;

/**
 * <p>
 * 审核与操作日志表 Mapper 接口
 * </p>
 *
 * @author huanlingjiekou
 * @since 2026-06-29
 */
@Mapper
public interface BottleAuditLogMapper extends BaseMapper<BottleAuditLog> {

}
