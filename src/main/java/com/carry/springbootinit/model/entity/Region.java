package com.carry.springbootinit.model.entity;

import com.baomidou.mybatisplus.annotation.TableName;
import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import java.time.LocalDateTime;
import java.io.Serializable;
import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.experimental.Accessors;

/**
 * <p>
 * 区域表
 * </p>
 *
 * @author wkr
 * @since 2025-08-18
 */
@Data
@EqualsAndHashCode(callSuper = false)
@Accessors(chain = true)
@TableName("region")
public class Region implements Serializable {

    private static final long serialVersionUID = 1L;

    /**
     * ID
     */
    @TableId(value = "id", type = IdType.AUTO)
    private Long id;

    /**
     * 区域名称
     */
    private String name;

    /**
     * 区域描述
     */
    private String description;

    /**
     * 省份ID
     */
    private Integer provinceId;

    /**
     * 省份
     */
    private String province;

    /**
     * 城市ID
     */
    private Integer cityId;

    /**
     * 城市
     */
    private String city;

    /**
     * 区ID
     */
    private Integer areaId;

    /**
     * 区
     */
    private String area;

    /**
     * 街道ID
     */
    private Integer streetId;

    /**
     * 街道
     */
    private String street;

    /**
     * 创建时间
     */
    private LocalDateTime createdTime;

    /**
     * 更新时间
     */
    private LocalDateTime updatedTime;

    /**
     * 逻辑删除
     */
    private Integer isDelete;


}
