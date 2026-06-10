package com.carry.springbootinit.controller;


import com.alibaba.dashscope.exception.NoApiKeyException;
import com.alibaba.dashscope.exception.UploadFileException;
import com.carry.springbootinit.serviceDomin.AiServiceDomain;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.annotation.Resource;
import lombok.Data;
import lombok.extern.slf4j.Slf4j;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/ai")
@Slf4j
@Tag(name = "AI调用控制器接口", description = "AI调用控制器接口")
public class AiController {


    @Resource
    private AiServiceDomain serviceDomain;

    @GetMapping("/imageEdit/{id}")
    @Operation(summary = "图片编辑", description = "图片编辑")
    public String imageEdit(@PathVariable("id") Long id) {
        return serviceDomain.imageEdit(id);
    }

    @Data
    public static class Base64Request {
        private String base64;
    }
    @PostMapping("/imageEditByBase64")
    @Operation(summary = "图片编辑ByBase64", description = "图片编辑ByBase64")
    public String imageEditByBase64(@RequestBody Base64Request base64Request) {
        return null;
        //return serviceDomain.imageEditByBase64(base64Request.getBase64());
    }

    @PostMapping("/imageByBase64")
    @Operation(summary = "图片ByBase64", description = "图片ByBase64")
    public String imageByBase64(@RequestBody Base64Request base64Request) throws NoApiKeyException, UploadFileException {
        return serviceDomain.imageByBase64(base64Request.getBase64());
    }


    @Data
    public static class Base64PostRequest {
        private String url;
        private String base64;
    }
    @PostMapping("/imageEditByGPT")
    @Operation(summary = "图片编辑ByGPT", description = "图片编辑ByGPT")
    public String imageEditByGPT(@RequestBody Base64PostRequest base64PostRequest) {
        return serviceDomain.imagEditByGPT(base64PostRequest);
    }


}
