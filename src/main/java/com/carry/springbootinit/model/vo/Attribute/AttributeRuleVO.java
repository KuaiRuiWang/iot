package com.carry.springbootinit.model.vo.Attribute;

import lombok.Data;

import java.io.Serial;
import java.io.Serializable;

@Data
public class AttributeRuleVO implements Serializable {

    @Serial
    private static final long serialVersionUID = 1L;

    private String ruleDescription;
    private Double thresholdValue;
    private String code;
    private String symbol;
    private String operatorName;
    private String operatorDescription;
}
