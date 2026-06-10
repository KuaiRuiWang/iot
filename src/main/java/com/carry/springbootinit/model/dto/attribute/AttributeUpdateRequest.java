package com.carry.springbootinit.model.dto.attribute;

import lombok.Data;

import java.io.Serializable;

@Data
public class AttributeUpdateRequest implements Serializable {
    private static final long serialVersionUID = 1L;
    private String valueName;
    private String unit;
    private String dataType;
}
