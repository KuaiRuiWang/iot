package com.carry.springbootinit.model.dto.region;

import lombok.Data;

import java.io.Serial;
import java.io.Serializable;

@Data
public class RegionUpdateRequest implements Serializable {
    @Serial
    private static final long serialVersionUID = 1L;
    private Long id;
    private String name;
    private String description;
    private Integer provinceId;
    private Integer cityId;
    private Integer areaId;
    private Integer streetId;
}
