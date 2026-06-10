package com.carry.springbootinit.model.dto.device;

import lombok.Data;

import java.io.Serial;
import java.io.Serializable;

@Data
public class DeviceAddRequest implements Serializable {
    @Serial
    private static final long serialVersionUID = 1L;

    private String name;

    private String description;

    private Long productId;

    private Long regionId;
}
