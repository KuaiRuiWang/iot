package com.carry.springbootinit.model.dto.operatordict;

import io.swagger.v3.oas.annotations.media.Schema;
import java.io.Serializable;
import lombok.Data;

/**
 * 操作符字典创建请求
 *
 * @author wkr
 */
@Data
@Schema(description = "操作符字典创建请求")
public class OperatorDictAddRequest implements Serializable {

    /**
     * 操作符编码，如 gt, lt, gte, lte, eq, neq
     */
    @Schema(description = "操作符编码", required = true, example = "EQ")
    private String code;

    /**
     * 操作符符号，如 >, <, >=, <=, =, !=
     */
    @Schema(description = "操作符符号", required = true, example = "=")
    private String symbol;

    /**
     * 操作符显示名称，如 大于、小于、等于
     */
    @Schema(description = "操作符名称", required = true, example = "等于")
    private String name;

    /**
     * 描述，如 大于某个阈值
     */
    @Schema(description = "描述", example = "判断两个值是否相等")
    private String description;

    private static final long serialVersionUID = 1L;
}