package com.yecao.club.controller;

import com.yecao.club.common.PageResult;
import com.yecao.club.common.Result;
import com.yecao.club.entity.EquipmentBorrow;
import com.yecao.club.service.EquipmentBorrowService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

/**
 * 器材借用管理控制器
 */
@RestController
@RequestMapping("/api/equipmentBorrow")
public class EquipmentBorrowController {

    @Autowired
    private EquipmentBorrowService equipmentBorrowService;

    /** 分页查询器材借用列表 */
    @GetMapping("/list")
    public Result<PageResult<EquipmentBorrow>> list(
            @RequestParam(defaultValue = "1") Integer pageNum,
            @RequestParam(defaultValue = "10") Integer pageSize,
            @RequestParam(required = false) Long equipmentId,
            @RequestParam(required = false) Long userId,
            @RequestParam(required = false) Integer status) {
        return Result.success(equipmentBorrowService.findList(pageNum, pageSize, equipmentId, userId, status));
    }

    /** 根据ID查询器材借用记录 */
    @GetMapping("/{id}")
    public Result<EquipmentBorrow> getById(@PathVariable Long id) {
        return Result.success(equipmentBorrowService.findById(id));
    }

    /** 新增器材借用 */
    @PostMapping
    public Result<Void> add(@RequestBody EquipmentBorrow borrow) {
        try {
            equipmentBorrowService.insert(borrow);
            return Result.success();
        } catch (RuntimeException e) {
            return Result.error(e.getMessage());
        }
    }

    /** 更新器材借用（含库存同步） */
    @PutMapping
    public Result<Void> update(@RequestBody EquipmentBorrow borrow) {
        try {
            equipmentBorrowService.update(borrow);
            return Result.success();
        } catch (RuntimeException e) {
            return Result.error(e.getMessage());
        }
    }

    /** 删除器材借用记录 */
    @DeleteMapping("/{id}")
    public Result<Void> delete(@PathVariable Long id) {
        try {
            equipmentBorrowService.deleteById(id);
            return Result.success();
        } catch (RuntimeException e) {
            return Result.error(e.getMessage());
        }
    }
}
