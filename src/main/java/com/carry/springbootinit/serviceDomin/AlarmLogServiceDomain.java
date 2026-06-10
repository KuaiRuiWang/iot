package com.carry.springbootinit.serviceDomin;

import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.carry.springbootinit.common.ErrorCode;
import com.carry.springbootinit.exception.BusinessException;
import com.carry.springbootinit.model.dto.alarmlog.AlarmLogQueryRequest;
import com.carry.springbootinit.model.entity.AlarmLog;
import com.carry.springbootinit.service.IAlarmLogService;
import jakarta.annotation.Resource;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.StringUtils;
import org.springframework.stereotype.Service;


import java.util.List;

/**
 * 报警日志业务逻辑
 *
 * @author wkr
 */
@Service
@Slf4j
public class AlarmLogServiceDomain {

    @Resource
    private IAlarmLogService alarmLogService;

    /**
     * 根据ID获取报警日志
     *
     * @param id 报警日志ID
     * @return 报警日志
     */
    public AlarmLog getById(Long id) {
        if (id == null || id <= 0) {
            throw new BusinessException(ErrorCode.PARAMS_ERROR, "报警日志ID不能为空");
        }
        AlarmLog alarmLog = alarmLogService.getById(id);
        if (alarmLog == null) {
            throw new BusinessException(ErrorCode.NOT_FOUND_ERROR, "报警日志不存在");
        }
        return alarmLog;
    }

    /**
     * 分页查询报警日志
     *
     * @param alarmLogQueryRequest 查询请求
     * @return 分页结果
     */
    public Page<AlarmLog> listByPage(AlarmLogQueryRequest alarmLogQueryRequest) {
        if (alarmLogQueryRequest == null) {
            throw new BusinessException(ErrorCode.PARAMS_ERROR, "查询参数不能为空");
        }

        long current = alarmLogQueryRequest.getCurrent();
        long size = alarmLogQueryRequest.getPageSize();
        
        // 构建查询条件
        QueryWrapper<AlarmLog> queryWrapper = getQueryWrapper(alarmLogQueryRequest);
        
        // 按创建时间倒序排列
        queryWrapper.orderByDesc("createdTime");
        
        return alarmLogService.page(new Page<>(current, size), queryWrapper);
    }

    /**
     * 查询所有报警日志
     *
     * @param alarmLogQueryRequest 查询请求
     * @return 报警日志列表
     */
    public List<AlarmLog> listAll(AlarmLogQueryRequest alarmLogQueryRequest) {
        //QueryWrapper<AlarmLog> queryWrapper = getQueryWrapper(alarmLogQueryRequest);
        QueryWrapper<AlarmLog> queryWrapper = new QueryWrapper<>();
        queryWrapper.orderByDesc("createdTime");
        return alarmLogService.list(queryWrapper);
    }

    /**
     * 删除报警日志
     *
     * @param id 报警日志ID
     * @return 是否删除成功
     */
    public boolean deleteById(Long id) {
        if (id == null || id <= 0) {
            throw new BusinessException(ErrorCode.PARAMS_ERROR, "报警日志ID不能为空");
        }
        
        // 检查报警日志是否存在
        AlarmLog alarmLog = alarmLogService.getById(id);
        if (alarmLog == null) {
            throw new BusinessException(ErrorCode.NOT_FOUND_ERROR, "报警日志不存在");
        }
        
        return alarmLogService.removeById(id);
    }

    /**
     * 批量删除报警日志
     *
     * @param ids 报警日志ID列表
     * @return 是否删除成功
     */
    public boolean deleteByIds(List<Long> ids) {
        if (ids == null || ids.isEmpty()) {
            throw new BusinessException(ErrorCode.PARAMS_ERROR, "报警日志ID列表不能为空");
        }
        
        return alarmLogService.removeByIds(ids);
    }

    /**
     * 构建查询条件
     *
     * @param alarmLogQueryRequest 查询请求
     * @return 查询条件
     */
    private QueryWrapper<AlarmLog> getQueryWrapper(AlarmLogQueryRequest alarmLogQueryRequest) {
        QueryWrapper<AlarmLog> queryWrapper = new QueryWrapper<>();
        
        if (alarmLogQueryRequest == null) {
            return queryWrapper;
        }
        
        Long id = alarmLogQueryRequest.getId();
        Long deviceId = alarmLogQueryRequest.getDeviceId();
        Long attributeId = alarmLogQueryRequest.getAttributeId();
        String attributeName = alarmLogQueryRequest.getAttributeName();
        Long ruleId = alarmLogQueryRequest.getRuleId();
        String ruleDescription = alarmLogQueryRequest.getRuleDescription();
        String operator = alarmLogQueryRequest.getOperator();
        String warnMessage = alarmLogQueryRequest.getWarnMessage();
        String searchText = alarmLogQueryRequest.getSearchText();
        
        // 精确匹配
        queryWrapper.eq(id != null, "id", id);
        queryWrapper.eq(deviceId != null, "deviceId", deviceId);
        queryWrapper.eq(attributeId != null, "attributeId", attributeId);
        queryWrapper.eq(ruleId != null, "ruleId", ruleId);
        queryWrapper.eq(StringUtils.isNotBlank(operator), "operator", operator);
        
        // 模糊匹配
        queryWrapper.like(StringUtils.isNotBlank(attributeName), "attributeName", attributeName);
        queryWrapper.like(StringUtils.isNotBlank(ruleDescription), "ruleDescription", ruleDescription);
        queryWrapper.like(StringUtils.isNotBlank(warnMessage), "warnMessage", warnMessage);
        
        // 时间范围查询
        if (alarmLogQueryRequest.getTriggeredTimeStart() != null) {
            queryWrapper.ge("triggeredTime", alarmLogQueryRequest.getTriggeredTimeStart());
        }
        if (alarmLogQueryRequest.getTriggeredTimeEnd() != null) {
            queryWrapper.le("triggeredTime", alarmLogQueryRequest.getTriggeredTimeEnd());
        }
        
        // 搜索文本（模糊搜索属性名称、规则描述、报警消息）
        if (StringUtils.isNotBlank(searchText)) {
            queryWrapper.and(wrapper -> wrapper
                    .like("attributeName", searchText)
                    .or()
                    .like("ruleDescription", searchText)
                    .or()
                    .like("warnMessage", searchText)
            );
        }
        
        return queryWrapper;
    }
}