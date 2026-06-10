package com.carry.springbootinit.controller;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.carry.springbootinit.annotation.AuthCheck;
import com.carry.springbootinit.common.BaseResponse;
import com.carry.springbootinit.common.ErrorCode;
import com.carry.springbootinit.common.ResultUtils;
import com.carry.springbootinit.constant.UserConstant;
import com.carry.springbootinit.exception.ThrowUtils;
import com.carry.springbootinit.model.dto.rule.RuleAddRequest;
import com.carry.springbootinit.model.dto.rule.RuleQueryRequest;
import com.carry.springbootinit.model.dto.rule.RuleUpdateRequest;
import com.carry.springbootinit.model.vo.RuleVO;
import com.carry.springbootinit.serviceDomin.RuleServiceDomain;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.annotation.Resource;
import lombok.extern.slf4j.Slf4j;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/**
 * 规则接口
 *
 * @author wkr
 */
@RestController
@RequestMapping("/rule")
@Slf4j
@Tag(name = "规则管理")
public class RuleController {

    @Resource
    private RuleServiceDomain ruleServiceDomain;

    /**
     * 创建规则
     *
     * @param ruleAddRequest 规则创建请求
     * @return 创建结果
     */
    @PostMapping("/add")
    @AuthCheck(mustRole = UserConstant.ADMIN_ROLE)
    @Operation(summary = "创建规则", description = "创建新的规则")
    public BaseResponse<Boolean> addRule(@RequestBody RuleAddRequest ruleAddRequest) {
        ThrowUtils.throwIf(ruleAddRequest == null, ErrorCode.PARAMS_ERROR, "请求参数为空");
        Boolean result = ruleServiceDomain.add(ruleAddRequest);
        return ResultUtils.success(result);
    }

    /**
     * 删除规则
     *
     * @param id 规则ID
     * @return 删除结果
     */
    @DeleteMapping("/delete/{id}")
    @AuthCheck(mustRole = UserConstant.ADMIN_ROLE)
    @Operation(summary = "删除规则", description = "根据ID删除规则")
    public BaseResponse<Boolean> deleteRule(@Parameter(description = "规则ID") @PathVariable("id") Long id) {
        ThrowUtils.throwIf(id == null || id <= 0, ErrorCode.PARAMS_ERROR, "规则ID无效");
        Boolean result = ruleServiceDomain.delete(id);
        return ResultUtils.success(result);
    }

    /**
     * 更新规则
     *
     * @param ruleUpdateRequest 规则更新请求
     * @return 更新结果
     */
    @PostMapping("/update")
    @AuthCheck(mustRole = UserConstant.ADMIN_ROLE)
    @Operation(summary = "更新规则", description = "更新规则信息")
    public BaseResponse<Boolean> updateRule(@RequestBody RuleUpdateRequest ruleUpdateRequest) {
        ThrowUtils.throwIf(ruleUpdateRequest == null, ErrorCode.PARAMS_ERROR, "请求参数为空");
        Boolean result = ruleServiceDomain.update(ruleUpdateRequest);
        return ResultUtils.success(result);
    }

    /**
     * 根据ID获取规则
     *
     * @param id 规则ID
     * @return 规则信息
     */
    @GetMapping("/get/{id}")
    @Operation(summary = "获取规则", description = "根据ID获取规则详情")
    public BaseResponse<RuleVO> getRuleById(@Parameter(description = "规则ID") @PathVariable("id") Long id) {
        ThrowUtils.throwIf(id == null || id <= 0, ErrorCode.PARAMS_ERROR, "规则ID无效");
        RuleVO rule = ruleServiceDomain.getById(id);
        return ResultUtils.success(rule);
    }

    /**
     * 分页获取规则列表
     *
     * @param ruleQueryRequest 查询请求
     * @return 分页结果
     */
    @PostMapping("/list/page")
    @Operation(summary = "分页查询规则", description = "分页获取规则列表")
    public BaseResponse<Page<RuleVO>> listRuleByPage(@RequestBody RuleQueryRequest ruleQueryRequest) {
        ThrowUtils.throwIf(ruleQueryRequest == null, ErrorCode.PARAMS_ERROR, "请求参数为空");
        Page<RuleVO> rulePage = ruleServiceDomain.listByPage(ruleQueryRequest);
        return ResultUtils.success(rulePage);
    }

    /**
     * 获取所有规则列表
     *
     * @return 规则列表
     */
    @GetMapping("/list/all")
    @Operation(summary = "获取所有规则", description = "获取所有规则列表")
    public BaseResponse<List<RuleVO>> listAllRules() {
        List<RuleVO> ruleList = ruleServiceDomain.listAll();
        return ResultUtils.success(ruleList);
    }
}