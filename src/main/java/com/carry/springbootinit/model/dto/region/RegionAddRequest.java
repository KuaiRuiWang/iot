package com.carry.springbootinit.model.dto.region;

import lombok.Data;
import org.springframework.boot.context.properties.bind.DefaultValue;
import org.springframework.web.bind.annotation.ModelAttribute;

@Data
public class RegionAddRequest {
    private String name;
    private String description;
    private Integer provinceId;
    private Integer cityId;
    private Integer areaId;
    private Integer streetId;
}
