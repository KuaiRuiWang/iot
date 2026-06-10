package com.carry.springbootinit.model.dto.product;

import lombok.Data;
import org.springframework.web.bind.annotation.RequestBody;

import java.io.Serial;
import java.io.Serializable;
import java.util.List;

@Data
public class ProductAddRequest implements Serializable {
    @Serial
    private static final long serialVersionUID = 1L;

    private String name;

    private List<Long> attributeIds;


}
