package com.carry.springbootinit.controller;

import com.carry.springbootinit.common.BaseResponse;
import com.carry.springbootinit.common.ErrorCode;
import com.carry.springbootinit.common.ResultUtils;
import com.carry.springbootinit.exception.BusinessException;
import com.carry.springbootinit.model.dto.product.ProductAddRequest;
import com.carry.springbootinit.model.dto.product.ProductUpdateRequest;
import com.carry.springbootinit.model.vo.product.ProductListVO;
import com.carry.springbootinit.serviceDomin.ProductServiceDomain;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.annotation.Resource;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/product")
@Tag(name = "产品控制器")
public class ProductController {
    @Resource
    private ProductServiceDomain productServiceDomain;
    @PostMapping("/add")
    @Operation(summary = "添加产品", description = "添加产品")
    public BaseResponse<Boolean> addProduct(@RequestBody ProductAddRequest productAddRequest) {
        return ResultUtils.success(productServiceDomain.add(productAddRequest));
    }

    @GetMapping("/list")
    @Operation(summary = "获取产品列表", description = "获取产品列表")
    public BaseResponse<List<ProductListVO>> getProductList() {
        return ResultUtils.success(productServiceDomain.list());
    }

    @PostMapping("/update")
    @Operation(summary = "更新产品", description = "更新产品")
    public BaseResponse<Boolean> updateProduct(@RequestBody ProductUpdateRequest productUpdateRequest) {
        return ResultUtils.success(productServiceDomain.update(productUpdateRequest));
    }

    @DeleteMapping("/delete/{id}")
    @Operation(summary = "删除产品", description = "删除产品")
    public BaseResponse<Boolean> deleteProduct(@PathVariable("id") Long id) {
        Boolean delete = productServiceDomain.delete(id);
        if (!delete) {
            throw new BusinessException(ErrorCode.OPERATION_ERROR);
        }
        return ResultUtils.success(true);
    }


}


