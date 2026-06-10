package com.carry.springbootinit.model.dto.operatordict;

import io.swagger.v3.oas.annotations.media.Schema;
import java.io.Serializable;
import lombok.Data;

/**
 * 操作符字典更新请求
 *
 * @author wkr
 */
@Data
@Schema(description = "操作符字典更新请求")
public class OperatorDictUpdateRequest implements Serializable {

    /**
     * 主键ID
     */
    @Schema(description = "操作符字典ID", required = true, example = "1")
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
    @Schema(description = "操作符名称", example = "等于")
    private String name;

    /**
     * 描述，如 大于某个阈值
     */
    @Schema(description = "描述", example = "判断两个值是否相等")
    private String description;

    private static final long serialVersionUID = 1L;
}