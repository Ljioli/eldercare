package com.eldercare.service;

import com.eldercare.dto.BedDTO;
import com.eldercare.dto.RoomDTO;
import com.eldercare.vo.BedVO;
import com.eldercare.vo.RoomVO;

import java.util.List;

/**
 * 房间床位服务（仅管理员）
 */
public interface RoomBedService {

    /**
     * 房间列表（含床位数统计）
     */
    List<RoomVO> listRooms(String keyword);

    /**
     * 新增房间
     */
    void createRoom(RoomDTO dto);

    /**
     * 编辑房间
     */
    void updateRoom(Long id, RoomDTO dto);

    /**
     * 删除房间（无床位时才能删）
     */
    void deleteRoom(Long id);

    /**
     * 床位列表（按房间/状态筛选）
     */
    List<BedVO> listBeds(Long roomId, Integer status);

    /**
     * 新增床位
     */
    void createBed(BedDTO dto);

    /**
     * 删除床位（空闲时才能删）
     */
    void deleteBed(Long id);

    /**
     * 给待入住老人分配空闲床位
     */
    void assignBed(Long elderId, Long bedId);

    /**
     * 换床：先释放旧床，再分配新床
     */
    void changeBed(Long elderId, Long newBedId);
}
