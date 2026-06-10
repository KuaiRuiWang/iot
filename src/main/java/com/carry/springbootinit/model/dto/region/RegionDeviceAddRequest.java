package com.carry.springbootinit.model.dto.region;

import lombok.Data;

@Data
public class RegionDeviceAddRequest {
    private Long regionId;
    private Long deviceId;
}
