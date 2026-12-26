package com.eldercare.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.eldercare.entity.CaregiverAssignment;
import org.apache.ibatis.annotations.Mapper;

/**
 * 护工-老人照护分配 Mapper
 */
@Mapper
public interface CaregiverAssignmentMapper extends BaseMapper<CaregiverAssignment> {
}
