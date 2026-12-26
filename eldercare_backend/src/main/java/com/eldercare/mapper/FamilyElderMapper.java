package com.eldercare.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.eldercare.entity.FamilyElder;
import org.apache.ibatis.annotations.Mapper;

/**
 * 家属-老人绑定关系 Mapper
 */
@Mapper
public interface FamilyElderMapper extends BaseMapper<FamilyElder> {
}
