package com.eldercare.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.eldercare.entity.Bed;
import org.apache.ibatis.annotations.Mapper;

/**
 * 床位 Mapper
 */
@Mapper
public interface BedMapper extends BaseMapper<Bed> {
}
