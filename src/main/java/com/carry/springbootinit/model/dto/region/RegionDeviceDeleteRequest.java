package com.carry.springbootinit.model.dto.region;

import lombok.Data;

import java.io.Serial;
import java.io.Serializable;

@Data
public class RegionDeviceDeleteRequest implements Serializable {
    @Serial
    private static final long serialVersionUID = -1L;

    private Long regionId;

    private Long deviceId;
}
