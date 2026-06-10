package com.carry.springbootinit.model.vo.product;

import com.carry.springbootinit.model.entity.Attribute;
import lombok.Data;

import java.io.Serializable;
import java.util.List;

@Data
public class ProductListVO implements Serializable {
    private Long id;

    private String name;

    private List<Attribute> attributes;

    private static final long serialVersionUID = 1L;
}
