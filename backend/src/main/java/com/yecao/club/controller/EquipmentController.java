package com.yecao.club.controller;

import com.yecao.club.common.PageResult;
import com.yecao.club.common.Result;
import com.yecao.club.entity.Equipment;
import com.yecao.club.service.EquipmentService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

/**
 * 器材管理控制器
 */
@RestController
@RequestMapping("/api/equipment")
public class EquipmentController {

    @Autowired
    private EquipmentService equipmentService;

    /** 分页查询器材列表 */
    @GetMapping("/list")
    public Result<PageResult<Equipment>> list(
            @RequestParam(defaultValue = "1") Integer pageNum,
            @RequestParam(defaultValue = "10") Integer pageSize,
            @RequestParam(required = false) String name,
            @RequestParam(required = false) String type,
            @RequestParam(required = false) Integer status) {
        return Result.success(equipmentService.findList(pageNum, pageSize, name, type, status));
    }

    /** 根据ID查询器材 */
    @GetMapping("/{id}")
    public Result<Equipment> getById(@PathVariable Long id) {
        return Result.success(equipmentService.findById(id));
    }

    /** 新增器材 */
    @PostMapping
    public Result<Void> add(@RequestBody Equipment equipment) {
        equipmentService.insert(equipment);
        return Result.success();
    }

    /** 更新器材 */
    @PutMapping
    public Result<Void> update(@RequestBody Equipment equipment) {
        equipmentService.update(equipment);
        return Result.success();
    }

    /** 删除器材 */
    @DeleteMapping("/{id}")
    public Result<Void> delete(@PathVariable Long id) {
        equipmentService.deleteById(id);
        return Result.success();
    }
}
