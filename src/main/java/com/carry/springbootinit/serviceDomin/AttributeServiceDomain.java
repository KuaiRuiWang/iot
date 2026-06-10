package com.carry.springbootinit.serviceDomin;

import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.carry.springbootinit.common.ErrorCode;
import com.carry.springbootinit.exception.BusinessException;
import com.carry.springbootinit.model.dto.attribute.AttributeAddRequest;
import com.carry.springbootinit.model.entity.*;
import com.carry.springbootinit.service.*;
import com.carry.springbootinit.model.vo.Attribute.AttributeRuleVO;
import jakarta.annotation.Resource;
import org.springframework.beans.BeanUtils;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.List;

@Service
public class AttributeServiceDomain {
    @Resource
    private IAttributeService attributeService;

    @Resource
    private IProductAttributeService productAttributeService;

    @Resource
    private IProductService productService;

    @Resource
    private IOperatorDictService operatorDictService;

    @Resource
    private IRuleService ruleService;

    private final List<String> dataTypeNames = new ArrayList<>(
            List.of("String", "Integer", "Long", "Double", "Float", "Boolean", "Date", "DateTime", "Time", "Timestamp")
    );

    public List<String> getDataTypeNames() {
        return dataTypeNames;
    }


    public Boolean add(AttributeAddRequest attributeAddRequest) {
        String dataType = attributeAddRequest.getDataType();
        if (!dataTypeNames.contains(dataType)) {
            throw new BusinessException(ErrorCode.PARAMS_ERROR,"添加了不存在的数据类型");
        }
        Attribute attribute = new Attribute();
        BeanUtils.copyProperties(attributeAddRequest, attribute);
        return attributeService.save(attribute);
    }

    public List<Attribute> list() {
        return attributeService.list();
    }

    public Boolean delete(Long id) {
        List<Long> productIdList = productAttributeService.list(
                new QueryWrapper<ProductAttribute>()
                        .eq("attributeId", id)
        ).stream().map(ProductAttribute::getProductId).toList();
        if (productIdList.size() > 0) {
            List<String> productNameList = productService.listByIds(productIdList)
                    .stream().map(Product::getName).toList();
            throw new BusinessException(
                    ErrorCode.OPERATION_ERROR, "该属性被产品使用，请先删除产品:"+productNameList);
        }
        return attributeService.removeById(id);
    }

    public Boolean update(Attribute attribute) {
        return attributeService.updateById(attribute);
    }

    public List<Attribute> listByIds(List<Long> ids) {
        return attributeService.listByIds(ids);
    }


    public List<AttributeRuleVO> getAttributeRule(Long attributeId) {
        List<Rule> ruleList = ruleService.list(new QueryWrapper<Rule>().eq("attributeId", attributeId));
        List<Long> operatorIdList = ruleList.stream().map(Rule::getOperatorId).toList();
        List<OperatorDict> operatorDicts = operatorDictService.listByIds(operatorIdList);
        List<AttributeRuleVO> attributeRuleVOList = new ArrayList<>();
        ruleList.forEach(rule -> {
            AttributeRuleVO attributeRuleVO = new AttributeRuleVO();
            attributeRuleVO.setRuleDescription(rule.getDescription());
            attributeRuleVO.setThresholdValue(rule.getThresholdValue());
            operatorDicts.forEach(operatorDict -> {
                if (operatorDict.getId().equals(rule.getOperatorId())) {
                    attributeRuleVO.setOperatorName(operatorDict.getName());
                    attributeRuleVO.setOperatorDescription(operatorDict.getDescription());
                    attributeRuleVO.setSymbol(operatorDict.getSymbol());
                }
            });
            attributeRuleVOList.add(attributeRuleVO);
        });
        return attributeRuleVOList;
    }
}
