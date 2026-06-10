package com.carry.springbootinit.controller;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.carry.springbootinit.annotation.AuthCheck;
import com.carry.springbootinit.common.BaseResponse;
import com.carry.springbootinit.common.DeleteRequest;
import com.carry.springbootinit.common.ErrorCode;
import com.carry.springbootinit.common.ResultUtils;
import com.carry.springbootinit.constant.UserConstant;
import com.carry.springbootinit.exception.BusinessException;
import com.carry.springbootinit.exception.ThrowUtils;
import com.carry.springbootinit.model.dto.operatordict.OperatorDictAddRequest;
import com.carry.springbootinit.model.dto.operatordict.OperatorDictQueryRequest;
import com.carry.springbootinit.model.dto.operatordict.OperatorDictUpdateRequest;
import com.carry.springbootinit.model.entity.OperatorDict;
import com.carry.springbootinit.serviceDomin.OperatorDictServiceDomain;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.annotation.Resource;
import lombok.extern.slf4j.Slf4j;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/**
 * 操作符字典管理
 */
@RestController
@RequestMapping("/operatorDict")
@Slf4j
@Tag(name = "操作符字典管理", description = "操作符字典相关接口")
public class OperatorDictController {

    @Resource
    private OperatorDictServiceDomain operatorDictServiceDomain;

    /**
     * 创建操作符字典
     *
     * @param operatorDictAddRequest 创建请求
     * @return 新创建的操作符字典ID
     */
    @PostMapping("/add")
    @AuthCheck(mustRole = UserConstant.ADMIN_ROLE)
    @Operation(summary = "创建操作符字典", description = "创建新的操作符字典条目")
    public BaseResponse<Long> addOperatorDict(@RequestBody OperatorDictAddRequest operatorDictAddRequest) {
        ThrowUtils.throwIf(operatorDictAddRequest == null, ErrorCode.PARAMS_ERROR);

        Long operatorDictId = operatorDictServiceDomain.addOperatorDict(operatorDictAddRequest);
        return ResultUtils.success(operatorDictId);
    }

    /**
     * 删除操作符字典
     *
     * @param deleteRequest 删除请求
     * @return 是否删除成功
     */
    @PostMapping("/delete")
    @AuthCheck(mustRole = UserConstant.ADMIN_ROLE)
    @Operation(summary = "删除操作符字典", description = "根据ID删除操作符字典条目")
    public BaseResponse<Boolean> deleteOperatorDict(@RequestBody DeleteRequest deleteRequest) {
        if (deleteRequest == null || deleteRequest.getId() <= 0) {
            throw new BusinessException(ErrorCode.PARAMS_ERROR);
        }

        Boolean result = operatorDictServiceDomain.deleteOperatorDict(deleteRequest.getId());
        return ResultUtils.success(result);
    }

    /**
     * 更新操作符字典
     *
     * @param operatorDictUpdateRequest 更新请求
     * @return 是否更新成功
     */
    @PostMapping("/update")
    @AuthCheck(mustRole = UserConstant.ADMIN_ROLE)
    @Operation(summary = "更新操作符字典", description = "更新操作符字典条目信息")
    public BaseResponse<Boolean> updateOperatorDict(@RequestBody OperatorDictUpdateRequest operatorDictUpdateRequest) {
        if (operatorDictUpdateRequest == null || operatorDictUpdateRequest.getId() <= 0) {
            throw new BusinessException(ErrorCode.PARAMS_ERROR);
        }

        Boolean result = operatorDictServiceDomain.updateOperatorDict(operatorDictUpdateRequest);
        return ResultUtils.success(result);
    }

    /**
     * 根据ID获取操作符字典
     *
     * @param id 操作符字典ID
     * @return 操作符字典
     */
    @GetMapping("/get")
    @Operation(summary = "获取操作符字典", description = "根据ID获取操作符字典详情")
    public BaseResponse<OperatorDict> getOperatorDictById(
            @Parameter(description = "操作符字典ID", required = true) long id) {
        ThrowUtils.throwIf(id <= 0, ErrorCode.PARAMS_ERROR);

        OperatorDict operatorDict = operatorDictServiceDomain.getOperatorDictById(id);
        return ResultUtils.success(operatorDict);
    }

    /**
     * 分页获取操作符字典列表
     *
     * @param operatorDictQueryRequest 查询请求
     * @return 分页结果
     */
    @PostMapping("/list/page")
    @Operation(summary = "分页查询操作符字典", description = "分页获取操作符字典列表，支持多条件查询")
    public BaseResponse<Page<OperatorDict>> listOperatorDictByPage(
            @RequestBody OperatorDictQueryRequest operatorDictQueryRequest) {
        long current = operatorDictQueryRequest.getCurrent();
        long size = operatorDictQueryRequest.getPageSize();

        Page<OperatorDict> operatorDictPage = operatorDictServiceDomain
                .listOperatorDictByPage(operatorDictQueryRequest);
        return ResultUtils.success(operatorDictPage);
    }

    /**
     * 获取所有操作符字典列表（不分页）
     *
     * @return 操作符字典列表
     */
    @GetMapping("/list")
    @Operation(summary = "获取所有操作符字典", description = "获取所有操作符字典列表，不分页")
    public BaseResponse<List<OperatorDict>> listOperatorDict() {
        List<OperatorDict> operatorDictList = operatorDictServiceDomain.listOperatorDict();
        return ResultUtils.success(operatorDictList);
    }
}
