package com.carry.springbootinit.model.entity;

import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.experimental.Accessors;

import java.io.Serializable;

@Data
@EqualsAndHashCode(callSuper = false)
@Accessors(chain = true)
@TableName("region_device")
public class RegionDevice implements Serializable {
    private static final long serialVersionUID = 1L;
    private Long id;
    private Long regionId;
    private Long deviceId;
}
