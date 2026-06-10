package com.carry.springbootinit.model.dto.alarmlog;

import com.carry.springbootinit.common.PageRequest;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;
import lombok.EqualsAndHashCode;

import java.time.LocalDateTime;

/**
 * 报警日志查询请求
 *
 * @author wkr
 */
@Schema(description = "报警日志查询请求")
@Data
@EqualsAndHashCode(callSuper = true)
public class AlarmLogQueryRequest extends PageRequest {

    /**
     * 主键ID
     */
    @Schema(description = "主键ID")
    private Long id;

    /**
     * 设备ID
     */
    @Schema(description = "设备ID")
    private Long deviceId;

    /**
     * 属性ID
     */
    @Schema(description = "属性ID")
    private Long attributeId;

    /**
     * 属性名称
     */
    @Schema(description = "属性名称")
    private String attributeName;

    /**
     * 规则ID
     */
    @Schema(description = "规则ID")
    private Long ruleId;

    /**
     * 规则描述
     */
    @Schema(description = "规则描述")
    private String ruleDescription;

    /**
     * 比较操作符
     */
    @Schema(description = "比较操作符")
    private String operator;

    /**
     * 报警消息
     */
    @Schema(description = "报警消息")
    private String warnMessage;

    /**
     * 报警触发时间开始
     */
    @Schema(description = "报警触发时间开始")
    private LocalDateTime triggeredTimeStart;

    /**
     * 报警触发时间结束
     */
    @Schema(description = "报警触发时间结束")
    private LocalDateTime triggeredTimeEnd;

    /**
     * 搜索文本（模糊搜索属性名称、规则描述、报警消息）
     */
    @Schema(description = "搜索文本")
    private String searchText;

    private static final long serialVersionUID = 1L;
}