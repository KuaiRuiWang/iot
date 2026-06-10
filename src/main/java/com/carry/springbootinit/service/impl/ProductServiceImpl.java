package com.carry.springbootinit.service.impl;

import com.carry.springbootinit.model.entity.Product;
import com.carry.springbootinit.mapper.ProductMapper;
import com.carry.springbootinit.service.IProductService;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import org.springframework.stereotype.Service;

/**
 * <p>
 * 产品表 服务实现类
 * </p>
 *
 * @author wkr
 * @since 2025-08-18
 */
@Service
public class ProductServiceImpl extends ServiceImpl<ProductMapper, Product> implements IProductService {

}
