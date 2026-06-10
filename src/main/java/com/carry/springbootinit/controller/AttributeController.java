package com.carry.springbootinit.controller;

import com.carry.springbootinit.common.BaseResponse;
import com.carry.springbootinit.common.ResultUtils;
import com.carry.springbootinit.model.dto.attribute.AttributeAddRequest;
import com.carry.springbootinit.model.entity.Attribute;
import com.carry.springbootinit.model.vo.Attribute.AttributeRuleVO;
import com.carry.springbootinit.serviceDomin.AttributeServiceDomain;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.annotation.Resource;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/attribute")
@Tag(name = "设备属性控制器")
public class AttributeController {
    @Resource
    private AttributeServiceDomain attributeServiceDomain;

    @PostMapping("/add")
    @Operation(summary = "添加设备属性", description = "添加设备属性")
    public BaseResponse<Boolean> addAttribute(@RequestBody AttributeAddRequest attributeAddRequest) {
        return ResultUtils.success(attributeServiceDomain.add(attributeAddRequest));
    }

    @GetMapping("/list")
    @Operation(summary = "获取属性列表", description = "获取属性列表")
    public BaseResponse<List<Attribute>> attributeList() {
        return ResultUtils.success(attributeServiceDomain.list());
    }

    @GetMapping("/listByIds/{ids}")
    @Operation(summary = "获取设备属性列表", description = "获取设备属性列表")
    public BaseResponse<List<Attribute>> getAttributeListByIds(@PathVariable("ids") List<Long> ids) {
        return ResultUtils.success(attributeServiceDomain.listByIds(ids));
    }

    @PostMapping("/delete/{id}")
    @Operation(summary = "删除设备属性", description = "删除设备属性")
    public BaseResponse<Boolean> deleteAttribute(@PathVariable("id") Long id) {
        return ResultUtils.success(attributeServiceDomain.delete(id));
    }

    @PostMapping("/update")
    @Operation(summary = "更新设备属性", description = "更新设备属性")
    public BaseResponse<Boolean> updateAttribute(@RequestBody Attribute attribute) {
        return ResultUtils.success(attributeServiceDomain.update(attribute));
    }

    @GetMapping("/dataTypeNames")
    @Operation(summary = "获取数据类型名称列表", description = "获取数据类型名称列表")
    public BaseResponse<List<String>> getAttributeDataTypeNames() {
        return ResultUtils.success(attributeServiceDomain.getDataTypeNames());
    }

   @GetMapping("/get/attribute/rule/{attributeId}")
   @Operation(summary = "获取设备属性规则", description = "获取设备属性规则")
    public BaseResponse<List<AttributeRuleVO>> getAttributeRule(@PathVariable("attributeId") Long attributeId) {
        return ResultUtils.success(attributeServiceDomain.getAttributeRule(attributeId));
    }
}
