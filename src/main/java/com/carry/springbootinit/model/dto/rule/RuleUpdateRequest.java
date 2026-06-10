package com.carry.springbootinit.model.dto.rule;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import java.io.Serializable;

/**
 * 规则更新请求
 *
 * @author wkr
 */
@Data
@Schema(description = "规则更新请求")
public class RuleUpdateRequest implements Serializable {

    private static final long serialVersionUID = 1L;

    /**
     * 主键
     */
    @Schema(description = "规则ID", requiredMode = Schema.RequiredMode.REQUIRED)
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
}