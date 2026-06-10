package com.carry.springbootinit.controller;

import com.carry.springbootinit.common.BaseResponse;
import com.carry.springbootinit.common.ErrorCode;
import com.carry.springbootinit.common.ImageBase64Util;
import com.carry.springbootinit.common.MinioUtil;
import com.carry.springbootinit.common.ResultUtils;
import com.carry.springbootinit.exception.BusinessException;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.HashMap;
import java.util.Map;
import java.util.UUID;

/**
 * 图片Base64转换接口
 *
* @author <a href="https://github.com/KuaiRuiWang">CarryWang</a>
 */
@Tag(name = "图片Base64转换", description = "提供图片与Base64编码之间的转换功能")
@RestController
@RequestMapping("/image")
@Slf4j
public class ImageController {

    private final MinioUtil minioUtil;

    @Value("${minio.publicUrl}")
    private String minioPublicUrl;

    public ImageController(MinioUtil minioUtil) {
        this.minioUtil = minioUtil;
    }

    /**
     * 图片文件转Base64编码
     *
     * @param file 上传的图片文件
     * @return Base64编码结果
     */
    @Operation(summary = "图片转Base64", description = "将上传的图片文件转换为Base64编码字符串")
    @PostMapping("/to-base64")
    public BaseResponse<Map<String, Object>> imageToBase64(
            @Parameter(description = "图片文件", required = true) @RequestParam("file") MultipartFile file) {

        // 参数校验
        if (file == null || file.isEmpty()) {
            throw new BusinessException(ErrorCode.PARAMS_ERROR, "图片文件不能为空");
        }

        // 检查文件类型
        String contentType = file.getContentType();
        if (contentType == null || !contentType.startsWith("image/")) {
            throw new BusinessException(ErrorCode.PARAMS_ERROR, "请上传有效的图片文件");
        }

        // 检查文件大小（限制10MB）
        long maxSize = 10 * 1024 * 1024; // 10MB
        if (file.getSize() > maxSize) {
            throw new BusinessException(ErrorCode.PARAMS_ERROR, "图片文件大小不能超过10MB");
        }

        try {
            // 转换为Base64
            String base64String = ImageBase64Util.inputStreamToBase64(file.getInputStream());
            if (StringUtils.isBlank(base64String)) {
                throw new BusinessException(ErrorCode.SYSTEM_ERROR, "图片转Base64失败");
            }

            // 构建返回结果
            Map<String, Object> result = new HashMap<>();
            result.put("base64", base64String);
            result.put("dataUrl", ImageBase64Util.getBase64DataUrl(base64String, contentType));
            result.put("fileName", file.getOriginalFilename());
            result.put("fileSize", file.getSize());
            result.put("mimeType", contentType);

            log.info("图片转Base64成功，文件名: {}, 大小: {} bytes", file.getOriginalFilename(), file.getSize());
            return ResultUtils.success(result);

        } catch (IOException e) {
            log.error("读取图片文件失败", e);
            throw new BusinessException(ErrorCode.SYSTEM_ERROR, "读取图片文件失败");
        }
    }

    /**
     * Base64编码转图片文件下载请求体
     */
    public static class Base64DownloadRequest {
        private String base64;
        private String format = "jpg";

        public String getBase64() {
            return base64;
        }

        public void setBase64(String base64) {
            this.base64 = base64;
        }

        public String getFormat() {
            return format;
        }

        public void setFormat(String format) {
            this.format = format;
        }
    }

    /**
     * Base64编码转图片上传到MinIO
     *
     * @param request Base64下载请求
     * @return 图片访问URL
     */
    @Operation(summary = "Base64转图片上传", description = "将Base64编码字符串转换为图片文件并上传到MinIO，返回访问URL")
    @PostMapping("/from-base64/upload")
    public BaseResponse<Map<String, Object>> base64ToImageUpload(
            @Parameter(description = "Base64上传请求", required = true) @RequestBody Base64DownloadRequest request) {

        String base64String = request.getBase64();
        String format = request.getFormat();

        // 参数校验
        if (StringUtils.isBlank(base64String)) {
            throw new BusinessException(ErrorCode.PARAMS_ERROR, "Base64字符串不能为空");
        }

        // 验证Base64字符串是否为有效图片
        if (!ImageBase64Util.isValidImageBase64(base64String)) {
            throw new BusinessException(ErrorCode.PARAMS_ERROR, "Base64字符串不是有效的图片数据");
        }

        // 转换为字节数组
        byte[] imageBytes = ImageBase64Util.base64ToBytes(base64String);
        if (imageBytes == null) {
            throw new BusinessException(ErrorCode.SYSTEM_ERROR, "Base64解码失败");
        }

        try {
            // 生成文件名：2025-8-26-UUID格式
            String dateStr = LocalDate.now().format(DateTimeFormatter.ofPattern("yyyy-M-d"));
            String uuid = UUID.randomUUID().toString().replace("-", "");
            String fileName = dateStr + "-" + uuid + "." + format.toLowerCase();

            // 上传到MinIO的iot桶的image路径下
            String objectName = "image/" + fileName;
            String contentType = "image/" + format.toLowerCase();

            minioUtil.uploadBytes("iot", objectName, imageBytes, contentType);

            // 构建自定义访问URL
            String accessUrl = minioPublicUrl + "/iot/" + objectName;

            // 构建返回结果
            Map<String, Object> result = new HashMap<>();
            result.put("fileName", fileName);
            result.put("accessUrl", accessUrl);
            result.put("fileSize", imageBytes.length);
            result.put("contentType", contentType);
            result.put("uploadTime", System.currentTimeMillis());

            log.info("Base64转图片上传成功，文件名: {}, 大小: {} bytes, URL: {}", fileName, imageBytes.length, accessUrl);
            return ResultUtils.success(result);

        } catch (Exception e) {
            log.error("Base64转图片上传失败", e);
            throw new BusinessException(ErrorCode.SYSTEM_ERROR, "图片上传失败: " + e.getMessage());
        }
    }

    /**
     * Base64验证请求体
     */
    public static class Base64ValidateRequest {
        private String base64;

        public String getBase64() {
            return base64;
        }

        public void setBase64(String base64) {
            this.base64 = base64;
        }
    }

    /**
     * Base64编码转换验证
     *
     * @param request Base64验证请求
     * @return 验证结果和图片信息
     */
    @Operation(summary = "Base64验证", description = "验证Base64字符串是否为有效的图片数据并返回图片信息")
    @PostMapping("/validate-base64")
    public BaseResponse<Map<String, Object>> validateBase64(
            @Parameter(description = "Base64验证请求", required = true) @RequestBody Base64ValidateRequest request) {

        String base64String = request.getBase64();

        // 参数校验
        if (StringUtils.isBlank(base64String)) {
            throw new BusinessException(ErrorCode.PARAMS_ERROR, "Base64字符串不能为空");
        }

        // 验证Base64字符串
        boolean isValid = ImageBase64Util.isValidImageBase64(base64String);

        Map<String, Object> result = new HashMap<>();
        result.put("isValid", isValid);

        if (isValid) {
            // 获取图片大小
            long imageSize = ImageBase64Util.getImageSizeFromBase64(base64String);
            result.put("imageSize", imageSize);
            result.put("imageSizeFormatted", formatFileSize(imageSize));

            // 生成预览用的DataURL
            String dataUrl = ImageBase64Util.getBase64DataUrl(base64String, "image/jpeg");
            result.put("previewDataUrl", dataUrl);

            log.info("Base64验证成功，图片大小: {} bytes", imageSize);
        } else {
            log.warn("Base64验证失败，不是有效的图片数据");
        }

        return ResultUtils.success(result);
    }

    /**
     * 批量图片转Base64
     *
     * @param files 图片文件数组
     * @return 批量转换结果
     */
    @Operation(summary = "批量图片转Base64", description = "批量将图片文件转换为Base64编码")
    @PostMapping("/batch-to-base64")
    public BaseResponse<Map<String, Object>> batchImageToBase64(
            @Parameter(description = "图片文件数组", required = true) @RequestParam("files") MultipartFile[] files) {

        // 参数校验
        if (files == null || files.length == 0) {
            throw new BusinessException(ErrorCode.PARAMS_ERROR, "请至少上传一个图片文件");
        }

        // 限制批量处理数量
        if (files.length > 10) {
            throw new BusinessException(ErrorCode.PARAMS_ERROR, "批量处理最多支持10个文件");
        }

        Map<String, Object> result = new HashMap<>();
        Map<String, Object> successResults = new HashMap<>();
        Map<String, String> failedResults = new HashMap<>();

        for (MultipartFile file : files) {
            String fileName = file.getOriginalFilename();

            try {
                // 检查文件类型
                String contentType = file.getContentType();
                if (contentType == null || !contentType.startsWith("image/")) {
                    failedResults.put(fileName, "不是有效的图片文件");
                    continue;
                }

                // 检查文件大小
                long maxSize = 5 * 1024 * 1024; // 批量处理限制5MB
                if (file.getSize() > maxSize) {
                    failedResults.put(fileName, "文件大小超过5MB限制");
                    continue;
                }

                // 转换为Base64
                String base64String = ImageBase64Util.inputStreamToBase64(file.getInputStream());
                if (StringUtils.isNotBlank(base64String)) {
                    Map<String, Object> fileResult = new HashMap<>();
                    fileResult.put("base64", base64String);
                    fileResult.put("dataUrl", ImageBase64Util.getBase64DataUrl(base64String, contentType));
                    fileResult.put("fileSize", file.getSize());
                    fileResult.put("mimeType", contentType);
                    successResults.put(fileName, fileResult);
                } else {
                    failedResults.put(fileName, "转换Base64失败");
                }

            } catch (IOException e) {
                log.error("处理文件失败: {}", fileName, e);
                failedResults.put(fileName, "读取文件失败: " + e.getMessage());
            }
        }

        result.put("success", successResults);
        result.put("failed", failedResults);
        result.put("totalCount", files.length);
        result.put("successCount", successResults.size());
        result.put("failedCount", failedResults.size());

        log.info("批量图片转Base64完成，总数: {}, 成功: {}, 失败: {}",
                files.length, successResults.size(), failedResults.size());

        return ResultUtils.success(result);
    }

    /**
     * 格式化文件大小
     *
     * @param size 文件大小（字节）
     * @return 格式化后的文件大小字符串
     */
    private String formatFileSize(long size) {
        if (size < 1024) {
            return size + " B";
        } else if (size < 1024 * 1024) {
            return String.format("%.2f KB", size / 1024.0);
        } else if (size < 1024 * 1024 * 1024) {
            return String.format("%.2f MB", size / (1024.0 * 1024.0));
        } else {
            return String.format("%.2f GB", size / (1024.0 * 1024.0 * 1024.0));
        }
    }
}