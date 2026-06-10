package com.carry.springbootinit.model.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.experimental.Accessors;

import java.io.Serializable;
import java.time.LocalDateTime;

/**
 * <p>
 * 设备表

 * </p>
 *
 * @author wkr
 * @since 2025-08-18
 */
@Data
@EqualsAndHashCode(callSuper = false)
@Accessors(chain = true)
@TableName("device")
public class Device implements Serializable {

    private static final long serialVersionUID = 1L;

    /**
     * 主键
     */
    @TableId(value = "id", type = IdType.AUTO)
    private Long id;

    /**
     * 设备名称
     */
    private String name;


    /**
     * 设备描述
     */
    private String description;

    /**
     * 设备所属区域ID

     */
    private Long regionId;

    /**
     * 设备所属产品
     */
    private Long productId;

    /**
     * 设备所属主题
     */
    private String topic;

    /**
     * 创建时间

     */
    private LocalDateTime createdTime;

    /**
     * 更新时间
     */
    private LocalDateTime updatedTime;

    /**
     * 设备状态：0-离线，1-在线，2-故障
     */
    private Integer status;

    /**
     * 逻辑删除
     */
    private Integer isDelete;


}
