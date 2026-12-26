package com.eldercare.service;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.eldercare.dto.ElderUpdateDTO;
import com.eldercare.vo.ElderDetailVO;
import com.eldercare.vo.ElderVO;

/**
 * 老人档案服务（仅管理员）
 */
public interface ElderService {

    /**
     * 分页查询老人档案（按姓名/状态/护理等级筛选）
     */
    Page<ElderVO> pageElders(long page, long size, String keyword, Integer status, Integer careLevel);

    /**
     * 老人档案详情（含身份证号，仅管理员）
     */
    ElderDetailVO detail(Long id);

    /**
     * 编辑老人档案
     */
    void update(Long id, ElderUpdateDTO dto);

    /**
     * 变更老人状态（待入住→在住、在住→外出、在住/外出→退住）
     * <p>退住时自动释放床位；状态变更写操作日志。</p>
     */
    void changeStatus(Long id, Integer targetStatus);
}
