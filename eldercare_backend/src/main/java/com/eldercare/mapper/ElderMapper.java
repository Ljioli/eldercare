package com.eldercare.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.eldercare.entity.Elder;
import org.apache.ibatis.annotations.Mapper;

/**
 * 老人信息 Mapper
 */
@Mapper
public interface ElderMapper extends BaseMapper<Elder> {
}
