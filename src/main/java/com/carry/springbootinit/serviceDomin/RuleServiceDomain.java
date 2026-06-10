package com.carry.springbootinit.serviceDomin;

import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.carry.springbootinit.common.ErrorCode;
import com.carry.springbootinit.exception.ThrowUtils;
import com.carry.springbootinit.model.dto.rule.RuleAddRequest;
import com.carry.springbootinit.model.dto.rule.RuleQueryRequest;
import com.carry.springbootinit.model.dto.rule.RuleUpdateRequest;
import com.carry.springbootinit.model.entity.Rule;
import com.carry.springbootinit.model.entity.OperatorDict;
import com.carry.springbootinit.model.vo.RuleVO;
import com.carry.springbootinit.service.IRuleService;
import com.carry.springbootinit.service.IOperatorDictService;
import jakarta.annotation.Resource;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.BeanUtils;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.stream.Collectors;

/**
 * 规则业务逻辑
 *
 * @author wkr
 */
@Service
@Slf4j
public class RuleServiceDomain {

    @Resource
    private IRuleService ruleService;

    @Resource
    private IOperatorDictService operatorDictService;

    /**
     * 添加规则
     *
     * @param ruleAddRequest 规则添加请求
     * @return 是否成功
     */
    public Boolean add(RuleAddRequest ruleAddRequest) {
        ThrowUtils.throwIf(ruleAddRequest == null, ErrorCode.PARAMS_ERROR, "请求参数为空");
        ThrowUtils.throwIf(ruleAddRequest.getAttributeId() == null, ErrorCode.PARAMS_ERROR, "属性ID不能为空");
        ThrowUtils.throwIf(ruleAddRequest.getOperatorId() == null, ErrorCode.PARAMS_ERROR, "比较方式ID不能为空");
        ThrowUtils.throwIf(ruleAddRequest.getThresholdValue() == null, ErrorCode.PARAMS_ERROR, "临界值不能为空");
        ThrowUtils.throwIf(StringUtils.isBlank(ruleAddRequest.getDescription()), ErrorCode.PARAMS_ERROR, "描述不能为空");
        
        Rule rule = new Rule();
        BeanUtils.copyProperties(ruleAddRequest, rule);
        return ruleService.save(rule);
    }

    /**
     * 删除规则
     *
     * @param id 规则ID
     * @return 是否成功
     */
    public Boolean delete(Long id) {
        ThrowUtils.throwIf(id == null || id <= 0, ErrorCode.PARAMS_ERROR, "规则ID无效");
        
        Rule rule = ruleService.getById(id);
        ThrowUtils.throwIf(rule == null, ErrorCode.NOT_FOUND_ERROR, "规则不存在");
        
        return ruleService.removeById(id);
    }

    /**
     * 更新规则
     *
     * @param ruleUpdateRequest 规则更新请求
     * @return 是否成功
     */
    public Boolean update(RuleUpdateRequest ruleUpdateRequest) {
        ThrowUtils.throwIf(ruleUpdateRequest == null, ErrorCode.PARAMS_ERROR, "请求参数为空");
        ThrowUtils.throwIf(ruleUpdateRequest.getId() == null || ruleUpdateRequest.getId() <= 0, ErrorCode.PARAMS_ERROR, "规则ID无效");
        
        Rule existRule = ruleService.getById(ruleUpdateRequest.getId());
        ThrowUtils.throwIf(existRule == null, ErrorCode.NOT_FOUND_ERROR, "规则不存在");
        
        // 验证更新字段
        if (ruleUpdateRequest.getAttributeId() != null) {
            ThrowUtils.throwIf(ruleUpdateRequest.getAttributeId() <= 0, ErrorCode.PARAMS_ERROR, "属性ID无效");
        }
        if (ruleUpdateRequest.getOperatorId() != null) {
            ThrowUtils.throwIf(ruleUpdateRequest.getOperatorId() <= 0, ErrorCode.PARAMS_ERROR, "比较方式ID无效");
        }
        if (StringUtils.isNotBlank(ruleUpdateRequest.getDescription())) {
            ThrowUtils.throwIf(ruleUpdateRequest.getDescription().length() > 500, ErrorCode.PARAMS_ERROR, "描述长度不能超过500字符");
        }
        
        Rule rule = new Rule();
        BeanUtils.copyProperties(ruleUpdateRequest, rule);
        return ruleService.updateById(rule);
    }

    /**
     * 根据ID获取规则
     *
     * @param id 规则ID
     * @return 规则信息
     */
    public RuleVO getById(Long id) {
        ThrowUtils.throwIf(id == null || id <= 0, ErrorCode.PARAMS_ERROR, "规则ID无效");
        
        Rule rule = ruleService.getById(id);
        ThrowUtils.throwIf(rule == null, ErrorCode.NOT_FOUND_ERROR, "规则不存在");
        
        return convertToVO(rule);
    }

    /**
     * 分页查询规则列表
     *
     * @param ruleQueryRequest 查询请求
     * @return 分页结果
     */
    public Page<RuleVO> listByPage(RuleQueryRequest ruleQueryRequest) {
        ThrowUtils.throwIf(ruleQueryRequest == null, ErrorCode.PARAMS_ERROR, "请求参数为空");
        
        long current = ruleQueryRequest.getCurrent();
        long pageSize = ruleQueryRequest.getPageSize();
        
        // 构建查询条件
        QueryWrapper<Rule> queryWrapper = new QueryWrapper<>();
        
        if (ruleQueryRequest.getId() != null) {
            queryWrapper.eq("id", ruleQueryRequest.getId());
        }
        if (ruleQueryRequest.getAttributeId() != null) {
            queryWrapper.eq("attributeId", ruleQueryRequest.getAttributeId());
        }
        if (ruleQueryRequest.getOperatorId() != null) {
            queryWrapper.eq("operatorId", ruleQueryRequest.getOperatorId());
        }
        if (ruleQueryRequest.getThresholdValue() != null) {
            queryWrapper.eq("thresholdValue", ruleQueryRequest.getThresholdValue());
        }
        if (StringUtils.isNotBlank(ruleQueryRequest.getDescription())) {
            queryWrapper.like("description", ruleQueryRequest.getDescription());
        }
        if (StringUtils.isNotBlank(ruleQueryRequest.getWarn())) {
            queryWrapper.like("warn", ruleQueryRequest.getWarn());
        }
        if (StringUtils.isNotBlank(ruleQueryRequest.getSearchText())) {
            queryWrapper.and(wrapper -> wrapper
                    .like("description", ruleQueryRequest.getSearchText())
                    .or()
                    .like("warn", ruleQueryRequest.getSearchText())
            );
        }
        
        // 按创建时间倒序排列
        queryWrapper.orderByDesc("createdTime");
        
        Page<Rule> rulePage = ruleService.page(new Page<>(current, pageSize), queryWrapper);
        
        // 转换为VO
        Page<RuleVO> ruleVOPage = new Page<>(current, pageSize, rulePage.getTotal());
        List<RuleVO> ruleVOList = rulePage.getRecords().stream()
                .map(this::convertToVO)
                .collect(Collectors.toList());
        ruleVOPage.setRecords(ruleVOList);
        
        return ruleVOPage;
    }

    /**
     * 获取所有规则列表
     *
     * @return 规则列表
     */
    public List<RuleVO> listAll() {
        List<Rule> rules = ruleService.list(new QueryWrapper<Rule>().orderByDesc("createdTime"));
        return rules.stream()
                .map(this::convertToVO)
                .collect(Collectors.toList());
    }

    /**
     * 将Rule实体转换为RuleVO
     *
     * @param rule 规则实体
     * @return 规则VO
     */
    private RuleVO convertToVO(Rule rule) {
        if (rule == null) {
            return null;
        }
        
        RuleVO ruleVO = new RuleVO();
        BeanUtils.copyProperties(rule, ruleVO);
        
        // 查询操作符信息
        if (rule.getOperatorId() != null) {
            OperatorDict operatorDict = operatorDictService.getById(rule.getOperatorId());
            if (operatorDict != null) {
                ruleVO.setOperatorCode(operatorDict.getCode());
                ruleVO.setOperatorSymbol(operatorDict.getSymbol());
                ruleVO.setOperatorName(operatorDict.getName());
                ruleVO.setOperatorDescription(operatorDict.getDescription());
            }
        }
        
        return ruleVO;
    }
}