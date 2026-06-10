package com.carry.springbootinit.model.vo.device;

import com.carry.springbootinit.model.entity.Attribute;
import lombok.Data;

import java.time.LocalDateTime;
import java.util.List;

@Data
public class DeviceListVO {
    private Long id;
    private String name;
    private String description;
    private String regionName;
    private Long regionId;
    private String productName;
    private Long productId;
    private List<Attribute> attributes;
    private String topic;
    private Integer status;
    private LocalDateTime createTime;
}
