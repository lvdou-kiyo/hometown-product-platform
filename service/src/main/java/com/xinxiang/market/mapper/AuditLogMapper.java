package com.xinxiang.market.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.xinxiang.market.domain.entity.AuditLog;
import org.apache.ibatis.annotations.Mapper;

@Mapper
public interface AuditLogMapper extends BaseMapper<AuditLog> {
}
