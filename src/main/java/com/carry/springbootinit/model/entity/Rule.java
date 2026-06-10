package com.carry.springbootinit.model.entity;

import com.baomidou.mybatisplus.annotation.TableName;
import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import java.time.LocalDateTime;
import java.io.Serializable;
import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.experimental.Accessors;
import io.swagger.v3.oas.annotations.media.Schema;

/**
 * <p>
 * 规则表
 * </p>
 *
 * @author wkr
 * @since 2025-08-24
 */
@Data
@EqualsAndHashCode(callSuper = false)
@Accessors(chain = true)
@TableName("rule")
@Schema(description = "规则实体")
public class Rule implements Serializable {

    private static final long serialVersionUID = 1L;

    /**
     * 主键
     */
    @TableId(value = "id", type = IdType.AUTO)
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
     * 规则创建时间
     */
    @Schema(description = "创建时间")
    private LocalDateTime createdTime;

    /**
     * 规则修改时间
     */
    @Schema(description = "更新时间")
    private LocalDateTime updatedTime;


}
