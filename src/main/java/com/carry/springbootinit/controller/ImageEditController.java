package com.carry.springbootinit.controller;

import com.alibaba.dashscope.exception.NoApiKeyException;
import com.alibaba.dashscope.exception.UploadFileException;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.carry.springbootinit.common.BaseResponse;
import com.carry.springbootinit.common.ResultUtils;
import com.carry.springbootinit.model.dto.imageEdit.ImageEditQueryRequest;
import com.carry.springbootinit.model.entity.ImageEdit;
import com.carry.springbootinit.serviceDomin.ImagEditServiceDomain;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.annotation.Resource;
import lombok.Data;
import lombok.extern.slf4j.Slf4j;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/imageEdit")
@Slf4j
@Tag(name = "图片标注接口", description = "图片标注接口")
public class ImageEditController {
    @Resource
    private ImagEditServiceDomain imagEditServiceDomain;

    @PostMapping("/list/page")
    @Operation(summary = "分页查询图片标注", description = "根据条件分页查询图片标注列表")
    public BaseResponse<Page<ImageEdit>> getImageEditListByPage(
            @Parameter(description = "分页查询请求参数", required = true) @RequestBody ImageEditQueryRequest imageEditQueryRequest) {
        Page<ImageEdit> result = imagEditServiceDomain.getImageEditListByPage(imageEditQueryRequest);
        log.info("分页查询图片标注，当前页: {}, 页大小: {}, 总记录数: {},数据{}",
                imageEditQueryRequest.getCurrent(), imageEditQueryRequest.getPageSize(), result.getTotal(),
                result.getRecords());
        return ResultUtils.success(result);
    }

    @GetMapping("/imagEditByQwenVl")
    @Operation(summary = "图片标注ByQwenVl", description = "图片标注ByQwenVl")
    public BaseResponse<String> imagEditByGwenVl(@RequestParam("id") Long id) throws NoApiKeyException, UploadFileException {
        String result = imagEditServiceDomain.imagEditByGwenVl(id);
        log.info("图片标注ByQwenVl，图片id: {}, 结果: {}", id, result);
        return ResultUtils.success(result);
    }

    @Data
    public static class Base64PostRequest {
        private String url;
        private String base64;
    }

    @PostMapping("/imagEditByApi")
    @Operation(summary = "图片标注ByApi", description = "图片标注ByApi")
    public BaseResponse<String> imagEditByApi(@RequestBody Base64PostRequest base64PostRequest) throws NoApiKeyException, UploadFileException {
        String result = imagEditServiceDomain.imagEditByApi(base64PostRequest.getUrl(), base64PostRequest.getBase64(),null);
        return ResultUtils.success(result);
    }

    @GetMapping("/imagEditByApiById")
    @Operation(summary = "图片标注ByApiById", description = "图片标注ByApiById")
    public BaseResponse<String> imagEditByApiById(@RequestParam("id") Long id){
        String result = imagEditServiceDomain.imagEditByApiById(id);
        return ResultUtils.success(result);
    }



}
