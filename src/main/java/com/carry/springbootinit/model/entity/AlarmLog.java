package com.carry.springbootinit.model.entity;

import com.baomidou.mybatisplus.annotation.TableName;
import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import io.swagger.v3.oas.annotations.media.Schema;
import java.time.LocalDateTime;
import java.io.Serializable;
import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.experimental.Accessors;

/**
 * <p>
 * 传感器报警日志表
 * </p>
 *
 * @author wkr
 * @since 2025-08-24
 */
@Schema(description = "报警日志实体")
@Data
@EqualsAndHashCode(callSuper = false)
@Accessors(chain = true)
@TableName("alarm_log")
public class AlarmLog implements Serializable {

    private static final long serialVersionUID = 1L;

    /**
     * 主键ID
     */
    @Schema(description = "主键ID")
    @TableId(value = "id", type = IdType.AUTO)
    private Long id;

    /**
     * 设备ID，关联 device表（可选，如果你的传感器属于某个设备）
     */
    @Schema(description = "设备ID")
    private Long deviceId;

    /**
     * 属性ID，如温度、湿度
     */
    @Schema(description = "属性ID")
    private Long attributeId;

    /**
     * 属性名称，如 温度、湿度（冗余，便于查询）
     */
    @Schema(description = "属性名称")
    private String attributeName;

    /**
     * 触发报警的规则ID，关联 rule表（可为空，比如某些报警不是由规则触发）
     */
    @Schema(description = "规则ID")
    private Long ruleId;

    /**
     * 规则描述（冗余，便于直接展示）
     */
    @Schema(description = "规则描述")
    private String ruleDescription;

    /**
     * 报警触发时的实际数值，如 39.5
     */
    @Schema(description = "报警触发时的实际数值")
    private Double value;

    /**
     * 报警阈值，如 38.0（根据规则）
     */
    @Schema(description = "报警阈值")
    private Double thresholdValue;

    /**
     * 比较操作符，如 gt, lt（来自 operator_dict.code）
     */
    @Schema(description = "比较操作符")
    private String operator;

    /**
     * 报警消息，如：温度超过阈值38.0°C，当前值39.5°C
     */
    @Schema(description = "报警消息")
    private String warnMessage;

    /**
     * 报警触发时间
     */
    @Schema(description = "报警触发时间")
    private LocalDateTime triggeredTime;

    /**
     * 记录创建时间
     */
    @Schema(description = "记录创建时间")
    private LocalDateTime createdTime;

    /**
     * 记录更新时间
     */
    @Schema(description = "记录更新时间")
    private LocalDateTime updatedTime;


}
