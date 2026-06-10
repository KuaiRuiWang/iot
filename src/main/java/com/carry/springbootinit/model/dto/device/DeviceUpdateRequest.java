package com.carry.springbootinit.model.dto.device;

import lombok.Data;

import java.io.Serial;
import java.io.Serializable;

@Data
public class DeviceUpdateRequest implements Serializable {
    @Serial
    private static final long serialVersionUID = 1L;

    private Long id;

    private String name;

    private Long regionId;

    private String description;

}
