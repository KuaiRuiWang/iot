package com.carry.springbootinit.service.impl;

import com.carry.springbootinit.model.entity.Attribute;
import com.carry.springbootinit.mapper.AttributeMapper;
import com.carry.springbootinit.service.IAttributeService;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import org.springframework.stereotype.Service;

/**
 * <p>
 * 产品属性表 服务实现类
 * </p>
 *
 * @author wkr
 * @since 2025-08-18
 */
@Service
public class AttributeServiceImpl extends ServiceImpl<AttributeMapper, Attribute> implements IAttributeService {

}
