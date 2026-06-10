package com.carry.springbootinit.model.vo;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import java.io.Serializable;
import java.time.LocalDateTime;

/**
 * 规则视图对象
 *
 * @author wkr
 */
@Data
@Schema(description = "规则视图对象")
public class RuleVO implements Serializable {

    private static final long serialVersionUID = 1L;

    /**
     * 主键
     */
    @Schema(description = "规则ID")
    private Long id;

    /**
     * 属性ID
     */
    @Schema(description = "属性ID")
    private Long attributeId;

    /**
     * 描述
     */
    @Schema(description = "规则描述")
    private String description;

    /**
     * 临界值
     */
    @Schema(description = "临界值")
    private Double thresholdValue;

    /**
     * 比较方式ID
     */
    @Schema(description = "比较方式ID")
    private Long operatorId;

    /**
     * 报警信息
     */
    @Schema(description = "报警信息")
    private String warn;

    /**
     * 创建时间
     */
    @Schema(description = "创建时间")
    private LocalDateTime createdTime;

    /**
     * 更新时间
     */
    @Schema(description = "更新时间")
    private LocalDateTime updatedTime;

    /**
     * 操作符编码
     */
    @Schema(description = "操作符编码")
    private String operatorCode;

    /**
     * 操作符符号
     */
    @Schema(description = "操作符符号")
    private String operatorSymbol;

    /**
     * 操作符名称
     */
    @Schema(description = "操作符名称")
    private String operatorName;

    /**
     * 操作符描述
     */
    @Schema(description = "操作符描述")
    private String operatorDescription;
}