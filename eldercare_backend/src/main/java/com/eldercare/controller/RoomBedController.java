package com.eldercare.controller;

import com.eldercare.common.RequireRole;
import com.eldercare.common.Result;
import com.eldercare.common.RoleConstants;
import com.eldercare.dto.BedDTO;
import com.eldercare.dto.RoomDTO;
import com.eldercare.service.RoomBedService;
import com.eldercare.vo.BedVO;
import com.eldercare.vo.RoomVO;
import jakarta.validation.Valid;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

/**
 * 房间与床位接口（仅管理员）
 */
@RestController
@RequestMapping("/room")
@RequireRole(RoleConstants.ADMIN)
public class RoomBedController {

    private final RoomBedService roomBedService;

    public RoomBedController(RoomBedService roomBedService) {
        this.roomBedService = roomBedService;
    }

    // ================= 房间 =================

    @GetMapping("/list")
    public Result<List<RoomVO>> listRooms(@RequestParam(required = false) String keyword) {
        return Result.success(roomBedService.listRooms(keyword));
    }

    @PostMapping
    public Result<Void> createRoom(@Valid @RequestBody RoomDTO dto) {
        roomBedService.createRoom(dto);
        return Result.success();
    }

    @PutMapping("/{id}")
    public Result<Void> updateRoom(@PathVariable Long id, @Valid @RequestBody RoomDTO dto) {
        roomBedService.updateRoom(id, dto);
        return Result.success();
    }

    @DeleteMapping("/{id}")
    public Result<Void> deleteRoom(@PathVariable Long id) {
        roomBedService.deleteRoom(id);
        return Result.success();
    }

    // ================= 床位 =================

    @GetMapping("/bed/list")
    public Result<List<BedVO>> listBeds(@RequestParam(required = false) Long roomId,
                                        @RequestParam(required = false) Integer status) {
        return Result.success(roomBedService.listBeds(roomId, status));
    }

    @PostMapping("/bed")
    public Result<Void> createBed(@Valid @RequestBody BedDTO dto) {
        roomBedService.createBed(dto);
        return Result.success();
    }

    @DeleteMapping("/bed/{id}")
    public Result<Void> deleteBed(@PathVariable Long id) {
        roomBedService.deleteBed(id);
        return Result.success();
    }

    /**
     * 分配床位给待入住老人
     */
    @PostMapping("/bed/assign")
    public Result<Void> assignBed(@RequestParam Long elderId, @RequestParam Long bedId) {
        roomBedService.assignBed(elderId, bedId);
        return Result.success();
    }

    /**
     * 换床（先释放旧床）
     */
    @PostMapping("/bed/change")
    public Result<Void> changeBed(@RequestParam Long elderId, @RequestParam Long newBedId) {
        roomBedService.changeBed(elderId, newBedId);
        return Result.success();
    }
}
