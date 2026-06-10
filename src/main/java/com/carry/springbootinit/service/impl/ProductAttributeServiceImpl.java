package com.carry.springbootinit.service.impl;

import com.carry.springbootinit.model.entity.ProductAttribute;
import com.carry.springbootinit.mapper.ProductAttributeMapper;
import com.carry.springbootinit.service.IProductAttributeService;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import org.springframework.stereotype.Service;

/**
 * <p>
 * 产品具有属性关联表 服务实现类
 * </p>
 *
 * @author wkr
 * @since 2025-08-18
 */
@Service
public class ProductAttributeServiceImpl extends ServiceImpl<ProductAttributeMapper, ProductAttribute> implements IProductAttributeService {

}
