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
 * 报警规则操作符字典表
 * </p>
 *
 * @author wkr
 * @since 2025-08-24
 */
@Data
@EqualsAndHashCode(callSuper = false)
@Accessors(chain = true)
@TableName("operator_dict")
@Schema(description = "操作符字典实体")
public class OperatorDict implements Serializable {

    private static final long serialVersionUID = 1L;

    /**
     * 主键ID
     */
    @TableId(value = "id", type = IdType.AUTO)
    @Schema(description = "主键ID", example = "1")
    private Long id;

    /**
     * 操作符编码，如 gt, lt, gte, lte, eq, neq
     */
    @Schema(description = "操作符编码", example = "EQ")
    private String code;

    /**
     * 操作符符号，如 >, <, >=, <=, =, !=
     */
    @Schema(description = "操作符符号", example = "=")
    private String symbol;

    /**
     * 操作符显示名称，如 大于、小于、等于
     */
    @Schema(description = "操作符显示名称", example = "等于")
    private String name;

    /**
     * 描述，如 大于某个阈值
     */
    @Schema(description = "描述", example = "判断两个值是否相等")
    private String description;

    /**
     * 创建时间
     */
    @Schema(description = "创建时间", example = "2023-01-01T00:00:00")
    private LocalDateTime createdTime;


}
