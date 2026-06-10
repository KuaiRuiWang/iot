package com.carry.springbootinit.model.dto.operatordict;

import com.carry.springbootinit.common.PageRequest;
import io.swagger.v3.oas.annotations.media.Schema;
import java.io.Serializable;
import lombok.Data;
import lombok.EqualsAndHashCode;

/**
 * 操作符字典查询请求
 *
 * @author wkr
 */
@EqualsAndHashCode(callSuper = true)
@Data
@Schema(description = "操作符字典查询请求")
public class OperatorDictQueryRequest extends PageRequest implements Serializable {

    /**
     * id
     */
    @Schema(description = "操作符字典ID", example = "1")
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
     * 搜索词（支持模糊搜索name、code、description）
     */
    @Schema(description = "搜索词，支持模糊搜索name、code、description", example = "等于")
    private String searchText;

    private static final long serialVersionUID = 1L;
}