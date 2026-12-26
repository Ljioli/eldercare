package com.eldercare.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.eldercare.entity.AdmissionApplication;
import org.apache.ibatis.annotations.Mapper;

/**
 * 入住申请 Mapper
 */
@Mapper
public interface AdmissionApplicationMapper extends BaseMapper<AdmissionApplication> {
}
