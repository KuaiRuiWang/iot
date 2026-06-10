package com.carry.springbootinit.controller;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.carry.springbootinit.common.BaseResponse;
import com.carry.springbootinit.common.DeleteRequest;
import com.carry.springbootinit.common.ErrorCode;
import com.carry.springbootinit.common.ResultUtils;
import com.carry.springbootinit.exception.BusinessException;
import com.carry.springbootinit.exception.ThrowUtils;
import com.carry.springbootinit.model.dto.alarmlog.AlarmLogQueryRequest;
import com.carry.springbootinit.model.entity.AlarmLog;
import com.carry.springbootinit.serviceDomin.AlarmLogServiceDomain;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.annotation.Resource;
import lombok.extern.slf4j.Slf4j;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/**
 * 报警日志接口
 *
 * @author wkr
 */
@RestController
@RequestMapping("/alarmLog")
@Slf4j
@Tag(name = "报警日志管理", description = "报警日志相关接口")
public class AlarmLogController {

    @Resource
    private AlarmLogServiceDomain alarmLogServiceDomain;

    /**
     * 根据ID获取报警日志
     *
     * @param id 报警日志ID
     * @return 报警日志信息
     */
    @GetMapping("/get")
    @Operation(summary = "根据ID获取报警日志", description = "根据ID获取报警日志详细信息")
    public BaseResponse<AlarmLog> getAlarmLogById(
            @Parameter(description = "报警日志ID", required = true) @RequestParam Long id) {
        if (id == null || id <= 0) {
            throw new BusinessException(ErrorCode.PARAMS_ERROR);
        }
        AlarmLog alarmLog = alarmLogServiceDomain.getById(id);
        return ResultUtils.success(alarmLog);
    }

    /**
     * 分页获取报警日志列表
     *
     * @param alarmLogQueryRequest 查询请求
     * @return 分页报警日志列表
     */
    @PostMapping("/list/page")
    @Operation(summary = "分页查询报警日志", description = "根据条件分页查询报警日志列表")
    public BaseResponse<Page<AlarmLog>> listAlarmLogByPage(
            @RequestBody AlarmLogQueryRequest alarmLogQueryRequest) {
        long size = alarmLogQueryRequest.getPageSize();
        // 限制爬虫
        ThrowUtils.throwIf(size > 20, ErrorCode.PARAMS_ERROR);
        Page<AlarmLog> alarmLogPage = alarmLogServiceDomain.listByPage(alarmLogQueryRequest);
        return ResultUtils.success(alarmLogPage);
    }

    /**
     * 获取所有报警日志
     *
     * @param alarmLogQueryRequest 查询请求
     * @return 所有报警日志列表
     */
    @PostMapping("/list/all")
    @Operation(summary = "查询所有报警日志", description = "根据条件查询所有报警日志")
    public BaseResponse<List<AlarmLog>> listAllAlarmLogs(
            @RequestBody AlarmLogQueryRequest alarmLogQueryRequest) {
        List<AlarmLog> alarmLogList = alarmLogServiceDomain.listAll(alarmLogQueryRequest);
        return ResultUtils.success(alarmLogList);
    }

    /**
     * 删除报警日志
     *
     * @param deleteRequest 删除请求
     * @return 是否删除成功
     */
    @PostMapping("/delete")
    @Operation(summary = "删除报警日志", description = "根据ID删除报警日志")
    public BaseResponse<Boolean> deleteAlarmLog(
            @RequestBody DeleteRequest deleteRequest) {
        if (deleteRequest == null || deleteRequest.getId() == null) {
            throw new BusinessException(ErrorCode.PARAMS_ERROR);
        }
        long id = deleteRequest.getId();
        boolean result = alarmLogServiceDomain.deleteById(id);
        return ResultUtils.success(result);
    }

    /**
     * 批量删除报警日志
     *
     * @param ids 报警日志ID列表
     * @return 是否删除成功
     */
    @PostMapping("/delete/batch")
    @Operation(summary = "批量删除报警日志", description = "根据ID列表批量删除报警日志")
    public BaseResponse<Boolean> batchDeleteAlarmLog(
            @Parameter(description = "报警日志ID列表", required = true) @RequestBody List<Long> ids) {
        if (ids == null || ids.isEmpty()) {
            throw new BusinessException(ErrorCode.PARAMS_ERROR, "ID列表不能为空");
        }
        boolean result = alarmLogServiceDomain.deleteByIds(ids);
        return ResultUtils.success(result);
    }
}