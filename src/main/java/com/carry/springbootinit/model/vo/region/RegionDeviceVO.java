package com.carry.springbootinit.model.vo.region;

import lombok.Data;

@Data
public class RegionDeviceVO {
    private Long DeviceId;
    private String name;
    private String description;
    private Integer status;
}
