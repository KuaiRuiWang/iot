package com.carry.springbootinit.serviceDomin;

import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.carry.springbootinit.common.ErrorCode;
import com.carry.springbootinit.exception.BusinessException;
import com.carry.springbootinit.model.dto.product.ProductAddRequest;
import com.carry.springbootinit.model.dto.product.ProductUpdateRequest;
import com.carry.springbootinit.model.entity.Attribute;
import com.carry.springbootinit.model.entity.Device;
import com.carry.springbootinit.model.entity.Product;
import com.carry.springbootinit.model.entity.ProductAttribute;
import com.carry.springbootinit.model.vo.product.ProductListVO;
import com.carry.springbootinit.service.IAttributeService;
import com.carry.springbootinit.service.IDeviceService;
import com.carry.springbootinit.service.IProductAttributeService;
import com.carry.springbootinit.service.IProductService;
import jakarta.annotation.Resource;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.ArrayList;
import java.util.List;

@Service
@Slf4j
public class ProductServiceDomain {
    @Resource
    private IProductService productService;
    @Resource
    private IProductAttributeService productAttributeService;
    @Resource
    private IAttributeService attributeService;

    @Resource
    private IDeviceService deviceService;


    @Transactional
    public Boolean add(ProductAddRequest productAddRequest) {
        // 检查数据类型是否存在
        List<Long> attributeIds = productAddRequest.getAttributeIds();
        List<Attribute> list = attributeService.listByIds(attributeIds);
        if (list.size() != attributeIds.size()){
            throw new BusinessException(ErrorCode.PARAMS_ERROR,"添加了不存在的数据类型");
        }
        // 添加产品
        Product product = new Product();
        product.setName(productAddRequest.getName());
        productService.save(product);
        Long productId = product.getId();
        // 添加产品属性
        attributeIds.forEach(attributeId -> {
            ProductAttribute productAttribute = new ProductAttribute();
            productAttribute.setProductId(productId);
            productAttribute.setAttributeId(attributeId);
            productAttributeService.save(productAttribute);
        });
        return true;
    }

    public List<ProductListVO> list() {
        // 获取产品列表
        List<Product> list = productService.list();
        List<ProductListVO> productListVOS =new ArrayList<>();
        list.forEach(product -> {
            ProductListVO productListVO = new ProductListVO();
            productListVO.setName(product.getName());
            productListVO.setId(product.getId());
            // 获取产品属性
            List<ProductAttribute> productAttributeList =
                    productAttributeService.list(
                            new QueryWrapper<ProductAttribute>().eq("productId", product.getId()));
            List<Long> attributeIds = new ArrayList<>();
            productAttributeList.forEach(productAttribute -> {
                attributeIds.add(productAttribute.getAttributeId());
            });
            productListVO.setAttributes(attributeService.listByIds(attributeIds));
            productListVOS.add(productListVO);
        });
        return productListVOS;
    }

    @Transactional
    public Boolean delete(Long id) {
        Device device = deviceService.getOne(new QueryWrapper<Device>().eq("productId", id));
        if (device != null){
            throw new BusinessException(ErrorCode.SYSTEM_ERROR,"请先删除该产品下的设备");
        }
        // 删除产品
        return productService.removeById(id) &&
                productAttributeService.remove(new QueryWrapper<ProductAttribute>().eq("productId", id));
    }

    @Transactional
    public Boolean update(ProductUpdateRequest productUpdateRequest) {
        // 检查数据类型是否存在
        List<Attribute> list = attributeService.listByIds(productUpdateRequest.getAttributeIds());
        if (list.size() != productUpdateRequest.getAttributeIds().size()){
            throw new BusinessException(ErrorCode.PARAMS_ERROR,"添加了不存在的数据类型");
        }
        // 修改产品
        Product product = productService.getById(productUpdateRequest.getId());
        productAttributeService.remove(new QueryWrapper<ProductAttribute>().eq("productId", product.getId()));
        product.setName(productUpdateRequest.getName());
        productService.updateById(product);
        // 添加产品属性
        productUpdateRequest.getAttributeIds().forEach(attributeId -> {
            ProductAttribute productAttribute = new ProductAttribute();
            productAttribute.setProductId(product.getId());
            productAttribute.setAttributeId(attributeId);
            productAttributeService.save(productAttribute);
        });
        return true;
    }
}
