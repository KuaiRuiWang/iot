package com.carry.springbootinit.model.dto.rule;

import com.carry.springbootinit.common.PageRequest;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;
import lombok.EqualsAndHashCode;

import java.io.Serializable;

/**
 * 规则查询请求
 *
 * @author wkr
 */
@EqualsAndHashCode(callSuper = true)
@Data
@Schema(description = "规则查询请求")
public class RuleQueryRequest extends PageRequest implements Serializable {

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
     * 搜索文本（用于模糊搜索描述和报警信息）
     */
    @Schema(description = "搜索文本，用于模糊搜索描述和报警信息")
    private String searchText;
}