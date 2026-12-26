package com.eldercare.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.eldercare.common.BusinessException;
import com.eldercare.common.UserContext;
import com.eldercare.dto.BedDTO;
import com.eldercare.dto.RoomDTO;
import com.eldercare.entity.Bed;
import com.eldercare.entity.Elder;
import com.eldercare.entity.Room;
import com.eldercare.mapper.BedMapper;
import com.eldercare.mapper.ElderMapper;
import com.eldercare.mapper.RoomMapper;
import com.eldercare.service.OperationLogService;
import com.eldercare.service.RoomBedService;
import com.eldercare.vo.BedVO;
import com.eldercare.vo.RoomVO;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.StringUtils;

import java.util.List;
import java.util.Map;
import java.util.function.Function;
import java.util.stream.Collectors;

/**
 * 房间床位服务实现（仅管理员）
 */
@Service
public class RoomBedServiceImpl implements RoomBedService {

    /** 床位状态 */
    private static final int BED_FREE = 0;     // 空闲
    private static final int BED_OCCUPIED = 1; // 已入住
    private static final int BED_REPAIR = 2;   // 维修中

    /** 老人状态 */
    private static final int ELDER_PENDING = 0; // 待入住
    private static final int ELDER_LIVING = 1;  // 在住

    private final RoomMapper roomMapper;
    private final BedMapper bedMapper;
    private final ElderMapper elderMapper;
    private final OperationLogService operationLogService;

    public RoomBedServiceImpl(RoomMapper roomMapper, BedMapper bedMapper,
                              ElderMapper elderMapper, OperationLogService operationLogService) {
        this.roomMapper = roomMapper;
        this.bedMapper = bedMapper;
        this.elderMapper = elderMapper;
        this.operationLogService = operationLogService;
    }

    @Override
    public List<RoomVO> listRooms(String keyword) {
        LambdaQueryWrapper<Room> wrapper = new LambdaQueryWrapper<>();
        if (StringUtils.hasText(keyword)) {
            wrapper.like(Room::getRoomNo, keyword);
        }
        wrapper.orderByAsc(Room::getFloor).orderByAsc(Room::getRoomNo);
        List<Room> rooms = roomMapper.selectList(wrapper);

        List<Long> roomIds = rooms.stream().map(Room::getId).toList();
        Map<Long, List<Bed>> bedGroup = roomIds.isEmpty() ? Map.of()
                : bedMapper.selectList(new LambdaQueryWrapper<Bed>().in(Bed::getRoomId, roomIds))
                        .stream().collect(Collectors.groupingBy(Bed::getRoomId));

        return rooms.stream().map(r -> {
            RoomVO vo = toRoomVO(r);
            List<Bed> beds = bedGroup.getOrDefault(r.getId(), List.of());
            vo.setBedCount((long) beds.size());
            vo.setFreeBedCount(beds.stream().filter(b -> b.getStatus() == BED_FREE).count());
            return vo;
        }).toList();
    }

    @Override
    public void createRoom(RoomDTO dto) {
        Long exists = roomMapper.selectCount(new LambdaQueryWrapper<Room>().eq(Room::getRoomNo, dto.getRoomNo()));
        if (exists != null && exists > 0) {
            throw new BusinessException("房间号已存在");
        }
        Room room = new Room();
        room.setRoomNo(dto.getRoomNo());
        room.setFloor(dto.getFloor());
        room.setRoomType(dto.getRoomType() == null ? 1 : dto.getRoomType());
        room.setCapacity(dto.getCapacity() == null ? 1 : dto.getCapacity());
        room.setStatus(1);
        roomMapper.insert(room);

        operationLogService.record(UserContext.getUserId(), UserContext.getUsername(), "房间管理",
                "新增房间：" + dto.getRoomNo(), "POST /room", "roomNo=" + dto.getRoomNo(), null, 1);
    }

    @Override
    public void updateRoom(Long id, RoomDTO dto) {
        Room room = requireRoom(id);
        room.setRoomNo(dto.getRoomNo());
        room.setFloor(dto.getFloor());
        room.setRoomType(dto.getRoomType());
        room.setCapacity(dto.getCapacity());
        roomMapper.updateById(room);

        operationLogService.record(UserContext.getUserId(), UserContext.getUsername(), "房间管理",
                "编辑房间：" + dto.getRoomNo(), "PUT /room/" + id, "id=" + id, null, 1);
    }

    @Override
    public void deleteRoom(Long id) {
        requireRoom(id);
        Long bedCount = bedMapper.selectCount(new LambdaQueryWrapper<Bed>().eq(Bed::getRoomId, id));
        if (bedCount != null && bedCount > 0) {
            throw new BusinessException("房间内还有床位，不能删除");
        }
        roomMapper.deleteById(id);

        operationLogService.record(UserContext.getUserId(), UserContext.getUsername(), "房间管理",
                "删除房间：" + id, "DELETE /room/" + id, "id=" + id, null, 1);
    }

    @Override
    public List<BedVO> listBeds(Long roomId, Integer status) {
        LambdaQueryWrapper<Bed> wrapper = new LambdaQueryWrapper<>();
        if (roomId != null) {
            wrapper.eq(Bed::getRoomId, roomId);
        }
        if (status != null) {
            wrapper.eq(Bed::getStatus, status);
        }
        wrapper.orderByAsc(Bed::getRoomId).orderByAsc(Bed::getBedNo);
        List<Bed> beds = bedMapper.selectList(wrapper);

        // 批量查房间号和老人姓名
        List<Long> roomIds = beds.stream().map(Bed::getRoomId).distinct().toList();
        Map<Long, String> roomNoMap = roomIds.isEmpty() ? Map.of()
                : roomMapper.selectBatchIds(roomIds).stream()
                        .collect(Collectors.toMap(Room::getId, Room::getRoomNo, (a, b) -> a));

        List<Long> elderIds = beds.stream().map(Bed::getElderId).filter(java.util.Objects::nonNull).distinct().toList();
        Map<Long, String> elderNameMap = elderIds.isEmpty() ? Map.of()
                : elderMapper.selectBatchIds(elderIds).stream()
                        .collect(Collectors.toMap(Elder::getId, Elder::getName, (a, b) -> a));

        return beds.stream().map(b -> toBedVO(b, roomNoMap.get(b.getRoomId()), elderNameMap.get(b.getElderId()))).toList();
    }

    @Override
    public void createBed(BedDTO dto) {
        requireRoom(dto.getRoomId());
        Bed bed = new Bed();
        bed.setRoomId(dto.getRoomId());
        bed.setBedNo(dto.getBedNo());
        bed.setStatus(BED_FREE);
        bedMapper.insert(bed);

        operationLogService.record(UserContext.getUserId(), UserContext.getUsername(), "床位管理",
                "新增床位：" + dto.getBedNo(), "POST /bed", "roomId=" + dto.getRoomId() + ",bedNo=" + dto.getBedNo(), null, 1);
    }

    @Override
    public void deleteBed(Long id) {
        Bed bed = requireBed(id);
        if (bed.getStatus() != BED_FREE) {
            throw new BusinessException("床位非空闲状态，不能删除");
        }
        bedMapper.deleteById(id);

        operationLogService.record(UserContext.getUserId(), UserContext.getUsername(), "床位管理",
                "删除床位：" + id, "DELETE /bed/" + id, "id=" + id, null, 1);
    }

    @Override
    @Transactional
    public void assignBed(Long elderId, Long bedId) {
        Elder elder = requireElder(elderId);
        Bed bed = requireBed(bedId);

        // 只能给待入住老人分配床位
        if (elder.getStatus() == null || elder.getStatus() != ELDER_PENDING) {
            throw new BusinessException("只能给待入住老人分配床位");
        }
        // 已占用床位不能重复分配
        if (bed.getStatus() == BED_OCCUPIED) {
            throw new BusinessException("该床位已被占用，不能重复分配");
        }
        if (bed.getStatus() == BED_REPAIR) {
            throw new BusinessException("该床位维修中，不能分配");
        }
        // 一个老人同时只能占一张床
        Long occupied = bedMapper.selectCount(new LambdaQueryWrapper<Bed>().eq(Bed::getElderId, elderId));
        if (occupied != null && occupied > 0) {
            throw new BusinessException("该老人已占用床位，请先换床或释放");
        }

        // 分配：床位占用 + 老人变在住
        bed.setStatus(BED_OCCUPIED);
        bed.setElderId(elderId);
        bedMapper.updateById(bed);

        elder.setStatus(ELDER_LIVING);
        elderMapper.updateById(elder);

        operationLogService.record(UserContext.getUserId(), UserContext.getUsername(), "床位分配",
                "分配床位给老人：" + elder.getName(), "POST /bed/assign",
                "elderId=" + elderId + ",bedId=" + bedId, null, 1);
    }

    @Override
    @Transactional
    public void changeBed(Long elderId, Long newBedId) {
        Elder elder = requireElder(elderId);
        Bed newBed = requireBed(newBedId);

        // 老人需在住或外出
        if (elder.getStatus() == null || (elder.getStatus() != ELDER_LIVING && elder.getStatus() != 2)) {
            throw new BusinessException("老人当前不在住，无法换床");
        }
        // 新床必须空闲
        if (newBed.getStatus() != BED_FREE) {
            throw new BusinessException("目标床位非空闲，不能换床");
        }

        // 先释放旧床
        Bed oldBed = bedMapper.selectOne(new LambdaQueryWrapper<Bed>().eq(Bed::getElderId, elderId));
        if (oldBed != null) {
            // 用 LambdaUpdateWrapper 显式置空 elder_id
            bedMapper.update(null, new com.baomidou.mybatisplus.core.conditions.update.LambdaUpdateWrapper<Bed>()
                    .eq(Bed::getId, oldBed.getId())
                    .set(Bed::getElderId, null)
                    .set(Bed::getStatus, BED_FREE));
        }

        // 再分配新床
        newBed.setStatus(BED_OCCUPIED);
        newBed.setElderId(elderId);
        bedMapper.updateById(newBed);

        // 若老人在外出，换床后保持在住
        elder.setStatus(ELDER_LIVING);
        elderMapper.updateById(elder);

        operationLogService.record(UserContext.getUserId(), UserContext.getUsername(), "床位分配",
                "老人换床：" + elder.getName(), "POST /bed/change",
                "elderId=" + elderId + ",newBedId=" + newBedId, null, 1);
    }

    private Room requireRoom(Long id) {
        Room room = roomMapper.selectById(id);
        if (room == null) {
            throw new BusinessException("房间不存在");
        }
        return room;
    }

    private Bed requireBed(Long id) {
        Bed bed = bedMapper.selectById(id);
        if (bed == null) {
            throw new BusinessException("床位不存在");
        }
        return bed;
    }

    private Elder requireElder(Long id) {
        Elder elder = elderMapper.selectById(id);
        if (elder == null) {
            throw new BusinessException("老人不存在");
        }
        return elder;
    }

    private RoomVO toRoomVO(Room r) {
        RoomVO vo = new RoomVO();
        vo.setId(r.getId());
        vo.setRoomNo(r.getRoomNo());
        vo.setFloor(r.getFloor());
        vo.setRoomType(r.getRoomType());
        vo.setRoomTypeName(roomTypeName(r.getRoomType()));
        vo.setCapacity(r.getCapacity());
        vo.setPricePerMonth(r.getPricePerMonth());
        vo.setStatus(r.getStatus());
        vo.setStatusName(roomStatusName(r.getStatus()));
        vo.setCreateTime(r.getCreateTime());
        return vo;
    }

    private BedVO toBedVO(Bed b, String roomNo, String elderName) {
        BedVO vo = new BedVO();
        vo.setId(b.getId());
        vo.setRoomId(b.getRoomId());
        vo.setRoomNo(roomNo);
        vo.setBedNo(b.getBedNo());
        vo.setStatus(b.getStatus());
        vo.setStatusName(bedStatusName(b.getStatus()));
        vo.setElderId(b.getElderId());
        vo.setElderName(elderName);
        vo.setCreateTime(b.getCreateTime());
        return vo;
    }

    private String bedStatusName(Integer status) {
        if (status == null) return "未知";
        return switch (status) {
            case BED_FREE -> "空闲";
            case BED_OCCUPIED -> "占用";
            case BED_REPAIR -> "维修";
            default -> "未知";
        };
    }

    private String roomTypeName(Integer type) {
        if (type == null) return "未知";
        return switch (type) {
            case 1 -> "单人间";
            case 2 -> "双人间";
            case 3 -> "三人间";
            case 4 -> "多人间";
            default -> "未知";
        };
    }

    private String roomStatusName(Integer status) {
        if (status == null) return "未知";
        return switch (status) {
            case 0 -> "停用";
            case 1 -> "可用";
            case 2 -> "已满";
            default -> "未知";
        };
    }
}
