package com.carry.springbootinit.model.vo.device;

import lombok.Data;
import org.apache.poi.ss.formula.functions.T;

import java.io.Serial;
import java.io.Serializable;
import java.util.List;

@Data
public class DeviceRunTimeDateVO implements Serializable {
    @Serial
    private static final long serialVersionUID = 1L;

    private String name;

    private String valueName;

    private String unit;

    private String value;

    private Long attributeId;
}
