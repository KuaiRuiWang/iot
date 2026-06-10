package com.carry.springbootinit.model.dto.attribute;

import lombok.Data;

import java.io.Serial;
import java.io.Serializable;

@Data
public class AttributeRuleAddRequest implements Serializable {
    @Serial
    private static final long serialVersionUID = 1L;

    private Long attributeId;
    private String description;
    private Double thresholdValue;
    private String operatorId;
    private String warn;
}
