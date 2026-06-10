package com.carry.springbootinit.controller;

import com.carry.springbootinit.common.BaseResponse;
import com.carry.springbootinit.common.ErrorCode;
import com.carry.springbootinit.common.MinioUtil;
import com.carry.springbootinit.common.ResultUtils;
import com.carry.springbootinit.exception.BusinessException;
import io.minio.StatObjectResponse;
import io.minio.messages.Bucket;
import io.minio.messages.Item;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.core.io.InputStreamResource;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.io.InputStream;
import java.net.URLEncoder;
import java.nio.charset.StandardCharsets;
import java.time.format.DateTimeFormatter;
import java.util.*;
import java.util.stream.Collectors;

/**
 * MinIO文件管理接口
 *
 * @author yupi
 */
@Tag(name = "MinIO文件管理", description = "MinIO文件上传、下载、删除等操作")
@RestController
@RequestMapping("/minio")
@Slf4j
@RequiredArgsConstructor
public class MinioController {

    private final MinioUtil minioUtil;

    /**
     * 文件上传
     *
     * @param file       上传的文件
     * @param bucketName 存储桶名称（可选，默认为default）
     * @param objectName 对象名称（可选，默认使用原文件名）
     * @return 上传结果
     */
    @Operation(summary = "文件上传", description = "上传文件到MinIO存储")
    @PostMapping("/upload")
   // @AuthCheck(mustRole = UserConstant.DEFAULT_ROLE)
    public BaseResponse<Map<String, String>> uploadFile(
            @Parameter(description = "上传的文件", required = true)
            @RequestParam("file") MultipartFile file,
            @Parameter(description = "存储桶名称")
            @RequestParam(value = "bucketName", defaultValue = "default") String bucketName,
            @Parameter(description = "对象名称")
            @RequestParam(value = "objectName", required = false) String objectName) {
        
        if (file.isEmpty()) {
            throw new BusinessException(ErrorCode.PARAMS_ERROR, "文件不能为空");
        }
        
        try {
            // 如果没有指定对象名称，使用原文件名
            if (objectName == null || objectName.trim().isEmpty()) {
                objectName = file.getOriginalFilename();
            }
            
            // 确保存储桶存在
            if (!minioUtil.bucketExists(bucketName)) {
                minioUtil.createBucket(bucketName);
            }
            
            // 上传文件
            String fileUrl = minioUtil.uploadFile(bucketName, objectName, file);
            
            Map<String, String> result = new HashMap<>();
            result.put("bucketName", bucketName);
            result.put("objectName", objectName);
            result.put("fileUrl", fileUrl);
            result.put("fileName", file.getOriginalFilename());
            result.put("fileSize", String.valueOf(file.getSize()));
            
            return ResultUtils.success(result);
        } catch (Exception e) {
            log.error("文件上传失败", e);
            throw new BusinessException(ErrorCode.SYSTEM_ERROR, "文件上传失败：" + e.getMessage());
        }
    }

    /**
     * 文件下载
     *
     * @param bucketName 存储桶名称
     * @param objectName 对象名称
     * @return 文件流
     */
    @Operation(summary = "文件下载", description = "从MinIO下载文件")
    @GetMapping("/download")
    //@AuthCheck(mustRole = UserConstant.DEFAULT_ROLE)
    public ResponseEntity<InputStreamResource> downloadFile(
            @Parameter(description = "存储桶名称", required = true)
            @RequestParam("bucketName") String bucketName,
            @Parameter(description = "对象名称", required = true)
            @RequestParam("objectName") String objectName) {
        
        try {
            InputStream inputStream = minioUtil.downloadFile(bucketName, objectName);
            
            // 设置响应头
            HttpHeaders headers = new HttpHeaders();
            headers.add(HttpHeaders.CONTENT_DISPOSITION, 
                    "attachment; filename=" + URLEncoder.encode(objectName, StandardCharsets.UTF_8));
            headers.setContentType(MediaType.APPLICATION_OCTET_STREAM);
            
            return ResponseEntity.ok()
                    .headers(headers)
                    .body(new InputStreamResource(inputStream));
        } catch (Exception e) {
            log.error("文件下载失败，bucket: {}, object: {}", bucketName, objectName, e);
            throw new BusinessException(ErrorCode.SYSTEM_ERROR, "文件下载失败：" + e.getMessage());
        }
    }

    /**
     * 删除文件
     *
     * @param bucketName 存储桶名称
     * @param objectName 对象名称
     * @return 删除结果
     */
    @Operation(summary = "删除文件", description = "从MinIO删除文件")
    @DeleteMapping("/delete")
    //@AuthCheck(mustRole = UserConstant.ADMIN_ROLE)
    public BaseResponse<String> deleteFile(
            @Parameter(description = "存储桶名称", required = true)
            @RequestParam("bucketName") String bucketName,
            @Parameter(description = "对象名称", required = true)
            @RequestParam("objectName") String objectName) {
        
        try {
            minioUtil.deleteFile(bucketName, objectName);
            return ResultUtils.success("文件删除成功");
        } catch (Exception e) {
            log.error("文件删除失败，bucket: {}, object: {}", bucketName, objectName, e);
            throw new BusinessException(ErrorCode.SYSTEM_ERROR, "文件删除失败：" + e.getMessage());
        }
    }

    /**
     * 获取文件访问URL
     *
     * @param bucketName 存储桶名称
     * @param objectName 对象名称
     * @return 文件访问URL
     */
    @Operation(summary = "获取文件URL", description = "获取文件的访问URL")
    @GetMapping("/url")
    //@AuthCheck(mustRole = UserConstant.DEFAULT_ROLE)
    public BaseResponse<Map<String, String>> getFileUrl(
            @Parameter(description = "存储桶名称", required = true)
            @RequestParam("bucketName") String bucketName,
            @Parameter(description = "对象名称", required = true)
            @RequestParam("objectName") String objectName) {
        
        try {
            String fileUrl = minioUtil.getObjectUrl(bucketName, objectName);
            
            Map<String, String> result = new HashMap<>();
            result.put("bucketName", bucketName);
            result.put("objectName", objectName);
            result.put("fileUrl", fileUrl);
            
            return ResultUtils.success(result);
        } catch (Exception e) {
            log.error("获取文件URL失败，bucket: {}, object: {}", bucketName, objectName, e);
            throw new BusinessException(ErrorCode.SYSTEM_ERROR, "获取文件URL失败：" + e.getMessage());
        }
    }

    /**
     * 获取临时文件访问URL
     *
     * @param bucketName 存储桶名称
     * @param objectName 对象名称
     * @param expires    过期时间（秒，默认3600秒）
     * @return 临时文件访问URL
     */
    @Operation(summary = "获取临时文件URL", description = "获取文件的临时访问URL")
    @GetMapping("/temp-url")
    //@AuthCheck(mustRole = UserConstant.DEFAULT_ROLE)
    public BaseResponse<Map<String, String>> getTempFileUrl(
            @Parameter(description = "存储桶名称", required = true)
            @RequestParam("bucketName") String bucketName,
            @Parameter(description = "对象名称", required = true)
            @RequestParam("objectName") String objectName,
            @Parameter(description = "过期时间（秒）")
            @RequestParam(value = "expires", defaultValue = "3600") long expires) {
        
        try {
            String tempUrl = minioUtil.getTempFileUrl(bucketName, objectName, expires);
            
            Map<String, String> result = new HashMap<>();
            result.put("bucketName", bucketName);
            result.put("objectName", objectName);
            result.put("tempUrl", tempUrl);
            result.put("expires", String.valueOf(expires));
            
            return ResultUtils.success(result);
        } catch (Exception e) {
            log.error("获取临时文件URL失败，bucket: {}, object: {}", bucketName, objectName, e);
            throw new BusinessException(ErrorCode.SYSTEM_ERROR, "获取临时文件URL失败：" + e.getMessage());
        }
    }

    /**
     * 检查存储桶是否存在
     *
     * @param bucketName 存储桶名称
     * @return 检查结果
     */
    @Operation(summary = "检查存储桶", description = "检查存储桶是否存在")
    @GetMapping("/bucket/exists")
    //@AuthCheck(mustRole = UserConstant.DEFAULT_ROLE)
    public BaseResponse<Map<String, Object>> bucketExists(
            @Parameter(description = "存储桶名称", required = true)
            @RequestParam("bucketName") String bucketName) {
        
        try {
            boolean exists = minioUtil.bucketExists(bucketName);
            
            Map<String, Object> result = new HashMap<>();
            result.put("bucketName", bucketName);
            result.put("exists", exists);
            
            return ResultUtils.success(result);
        } catch (Exception e) {
            log.error("检查存储桶失败，bucket: {}", bucketName, e);
            throw new BusinessException(ErrorCode.SYSTEM_ERROR, "检查存储桶失败：" + e.getMessage());
        }
    }

    /**
     * 创建存储桶
     *
     * @param bucketName 存储桶名称
     * @return 创建结果
     */
    @Operation(summary = "创建存储桶", description = "创建新的存储桶")
    @PostMapping("/bucket/create")
    //@AuthCheck(mustRole = UserConstant.ADMIN_ROLE)
    public BaseResponse<String> createBucket(
            @Parameter(description = "存储桶名称", required = true)
            @RequestParam("bucketName") String bucketName) {
        
        try {
            if (minioUtil.bucketExists(bucketName)) {
                throw new BusinessException(ErrorCode.PARAMS_ERROR, "存储桶已存在");
            }
            
            minioUtil.createBucket(bucketName);
            return ResultUtils.success("存储桶创建成功");
        } catch (BusinessException e) {
            throw e;
        } catch (Exception e) {
            log.error("创建存储桶失败，bucket: {}", bucketName, e);
            throw new BusinessException(ErrorCode.SYSTEM_ERROR, "创建存储桶失败：" + e.getMessage());
        }
    }

    /**
     * 列出所有存储桶
     *
     * @return 存储桶列表
     */
    @Operation(summary = "列出所有存储桶", description = "获取所有存储桶的列表")
    @GetMapping("/buckets")
    //@AuthCheck(mustRole = UserConstant.DEFAULT_ROLE)
    public BaseResponse<List<Map<String, Object>>> listBuckets() {
        try {
            List<Bucket> buckets = minioUtil.listBuckets();
            
            List<Map<String, Object>> result = buckets.stream().map(bucket -> {
                Map<String, Object> bucketInfo = new HashMap<>();
                bucketInfo.put("name", bucket.name());
                bucketInfo.put("creationDate", bucket.creationDate().format(DateTimeFormatter.ISO_LOCAL_DATE_TIME));
                return bucketInfo;
            }).collect(Collectors.toList());
            
            return ResultUtils.success(result);
        } catch (Exception e) {
            log.error("获取存储桶列表失败", e);
            throw new BusinessException(ErrorCode.SYSTEM_ERROR, "获取存储桶列表失败：" + e.getMessage());
        }
    }

    /**
     * 列出存储桶中的对象
     *
     * @param bucketName 存储桶名称
     * @param prefix     对象名称前缀
     * @param recursive  是否递归列出
     * @return 对象列表
     */
    @Operation(summary = "列出存储桶对象", description = "列出指定存储桶中的所有对象")
    @GetMapping("/objects")
    //@AuthCheck(mustRole = UserConstant.DEFAULT_ROLE)
    public BaseResponse<List<Map<String, Object>>> listObjects(
            @Parameter(description = "存储桶名称", required = true)
            @RequestParam("bucketName") String bucketName,
            @Parameter(description = "对象名称前缀")
            @RequestParam(value = "prefix", required = false) String prefix,
            @Parameter(description = "是否递归列出")
            @RequestParam(value = "recursive", defaultValue = "true") boolean recursive) {
        
        try {
            List<Item> items = minioUtil.listObjects(bucketName, prefix, recursive);
            
            List<Map<String, Object>> result = items.stream().map(item -> {
                Map<String, Object> objectInfo = new HashMap<>();
                objectInfo.put("objectName", item.objectName());
                objectInfo.put("size", item.size());
                objectInfo.put("isDir", item.isDir());
                objectInfo.put("lastModified", item.lastModified() != null ? 
                        item.lastModified().format(DateTimeFormatter.ISO_LOCAL_DATE_TIME) : null);
                objectInfo.put("etag", item.etag());
                objectInfo.put("storageClass", item.storageClass());
                return objectInfo;
            }).collect(Collectors.toList());
            
            return ResultUtils.success(result);
        } catch (Exception e) {
            log.error("列出对象失败，bucket: {}, prefix: {}", bucketName, prefix, e);
            throw new BusinessException(ErrorCode.SYSTEM_ERROR, "列出对象失败：" + e.getMessage());
        }
    }

    /**
     * 获取对象详细信息
     *
     * @param bucketName 存储桶名称
     * @param objectName 对象名称
     * @return 对象详细信息
     */
    @Operation(summary = "获取对象信息", description = "获取指定对象的详细信息")
    @GetMapping("/object/info")
    //@AuthCheck(mustRole = UserConstant.DEFAULT_ROLE)
    public BaseResponse<Map<String, Object>> getObjectInfo(
            @Parameter(description = "存储桶名称", required = true)
            @RequestParam("bucketName") String bucketName,
            @Parameter(description = "对象名称", required = true)
            @RequestParam("objectName") String objectName) {
        
        try {
            StatObjectResponse objectStat = minioUtil.getObjectInfo(bucketName, objectName);
        Map<String, Object> result = new HashMap<>();
        result.put("bucketName", objectStat.bucket());
        result.put("objectName", objectStat.object());
        result.put("size", objectStat.size());
        result.put("contentType", objectStat.contentType());
        result.put("etag", objectStat.etag());
        result.put("lastModified", objectStat.lastModified() != null ?
                objectStat.lastModified().format(DateTimeFormatter.ISO_LOCAL_DATE_TIME) : null);
        result.put("metadata", objectStat.userMetadata());
            
            return ResultUtils.success(result);
        } catch (Exception e) {
            log.error("获取对象信息失败，bucket: {}, object: {}", bucketName, objectName, e);
            throw new BusinessException(ErrorCode.SYSTEM_ERROR, "获取对象信息失败：" + e.getMessage());
        }
    }

    /**
     * 批量删除对象
     *
     * @param bucketName  存储桶名称
     * @param objectNames 对象名称列表
     * @return 删除结果
     */
    @Operation(summary = "批量删除对象", description = "批量删除指定的对象")
    @DeleteMapping("/objects/batch")
    //@AuthCheck(mustRole = UserConstant.ADMIN_ROLE)
    public BaseResponse<Map<String, Object>> deleteObjects(
            @Parameter(description = "存储桶名称", required = true)
            @RequestParam("bucketName") String bucketName,
            @Parameter(description = "对象名称列表", required = true)
            @RequestBody List<String> objectNames) {
        
        try {
            List<String> errors = minioUtil.deleteObjects(bucketName, objectNames);
            
            Map<String, Object> result = new HashMap<>();
            result.put("bucketName", bucketName);
            result.put("requestCount", objectNames.size());
            result.put("errorCount", errors.size());
            result.put("successCount", objectNames.size() - errors.size());
            result.put("errors", errors);
            
            return ResultUtils.success(result);
        } catch (Exception e) {
            log.error("批量删除对象失败，bucket: {}", bucketName, e);
            throw new BusinessException(ErrorCode.SYSTEM_ERROR, "批量删除对象失败：" + e.getMessage());
        }
    }

    /**
     * 复制对象
     *
     * @param sourceBucket      源存储桶
     * @param sourceObject      源对象名称
     * @param destinationBucket 目标存储桶
     * @param destinationObject 目标对象名称
     * @return 复制结果
     */
    @Operation(summary = "复制对象", description = "将对象从一个位置复制到另一个位置")
    @PostMapping("/object/copy")
    //@AuthCheck(mustRole = UserConstant.DEFAULT_ROLE)
    public BaseResponse<String> copyObject(
            @Parameter(description = "源存储桶名称", required = true)
            @RequestParam("sourceBucket") String sourceBucket,
            @Parameter(description = "源对象名称", required = true)
            @RequestParam("sourceObject") String sourceObject,
            @Parameter(description = "目标存储桶名称", required = true)
            @RequestParam("destinationBucket") String destinationBucket,
            @Parameter(description = "目标对象名称", required = true)
            @RequestParam("destinationObject") String destinationObject) {
        
        try {
            minioUtil.copyObject(sourceBucket, sourceObject, destinationBucket, destinationObject);
            return ResultUtils.success("对象复制成功");
        } catch (Exception e) {
            log.error("复制对象失败，从 {}/{} 到 {}/{}", 
                    sourceBucket, sourceObject, destinationBucket, destinationObject, e);
            throw new BusinessException(ErrorCode.SYSTEM_ERROR, "复制对象失败：" + e.getMessage());
        }
    }

    /**
     * 检查对象是否存在
     *
     * @param bucketName 存储桶名称
     * @param objectName 对象名称
     * @return 检查结果
     */
    @Operation(summary = "检查对象存在", description = "检查指定对象是否存在")
    @GetMapping("/object/exists")
    //@AuthCheck(mustRole = UserConstant.DEFAULT_ROLE)
    public BaseResponse<Map<String, Object>> objectExists(
            @Parameter(description = "存储桶名称", required = true)
            @RequestParam("bucketName") String bucketName,
            @Parameter(description = "对象名称", required = true)
            @RequestParam("objectName") String objectName) {
        
        try {
            boolean exists = minioUtil.objectExists(bucketName, objectName);
            
            Map<String, Object> result = new HashMap<>();
            result.put("bucketName", bucketName);
            result.put("objectName", objectName);
            result.put("exists", exists);
            
            return ResultUtils.success(result);
        } catch (Exception e) {
            log.error("检查对象存在失败，bucket: {}, object: {}", bucketName, objectName, e);
            throw new BusinessException(ErrorCode.SYSTEM_ERROR, "检查对象存在失败：" + e.getMessage());
        }
    }

    /**
     * 获取存储桶统计信息
     *
     * @param bucketName 存储桶名称
     * @return 统计信息
     */
    @Operation(summary = "获取存储桶统计", description = "获取存储桶的使用情况统计")
    @GetMapping("/bucket/stats")
    //@AuthCheck(mustRole = UserConstant.DEFAULT_ROLE)
    public BaseResponse<Map<String, Object>> getBucketStats(
            @Parameter(description = "存储桶名称", required = true)
            @RequestParam("bucketName") String bucketName) {
        
        try {
            Map<String, Object> stats = minioUtil.getBucketStats(bucketName);
            return ResultUtils.success(stats);
        } catch (Exception e) {
            log.error("获取存储桶统计信息失败，bucket: {}", bucketName, e);
            throw new BusinessException(ErrorCode.SYSTEM_ERROR, "获取存储桶统计信息失败：" + e.getMessage());
        }
    }
}