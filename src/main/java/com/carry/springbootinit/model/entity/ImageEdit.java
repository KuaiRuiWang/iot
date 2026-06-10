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
 * 图片标注表
 * </p>
 *
 * @author wkr
 * @since 2025-08-26
 */
@Data
@EqualsAndHashCode(callSuper = false)
@Accessors(chain = true)
@TableName("image_edit")
public class ImageEdit implements Serializable {

    private static final long serialVersionUID = 1L;

    /**
     * 主键
     */
    @TableId(value = "id", type = IdType.AUTO)
    private Long id;

    /**
     * 原始图像URL
     */
    private String originalImageUrl;

    /**
     * 标注图像URL
     */
    private String MarkedImageUrl;

    /**
     * 设备ID
     */
    private Long deviceId;

    /**
     * 设备信息
     */
    private String deviceInfo;


    /**
     * 备注
     */
    private String marked;

    /**
     * 创建时间
     */
    private LocalDateTime createdTime;

    /**
     * 修改时间
     */
    private LocalDateTime updatedTime;


}
