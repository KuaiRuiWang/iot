package com.carry.springbootinit.common;

import io.minio.*;
import io.minio.http.Method;
import io.minio.messages.Bucket;
import io.minio.messages.Item;
import io.minio.messages.DeleteObject;
import io.minio.messages.DeleteError;
import io.minio.StatObjectResponse;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;
import org.springframework.web.multipart.MultipartFile;

import java.io.InputStream;
import java.net.URL;
import java.time.Duration;
import java.time.ZonedDateTime;
import java.util.List;
import java.util.ArrayList;
import java.util.stream.Collectors;
import java.util.stream.StreamSupport;

/**
 * MinIO 工具类，提供文件上传、下载、删除、获取URL等常用操作
 */
@Slf4j
@Component
@RequiredArgsConstructor
public class MinioUtil {

    private final MinioClient minioClient;

    /**
     * 检查存储桶是否存在
     *
     * @param bucketName 存储桶名称
     * @return 是否存在
     */
    public boolean bucketExists(String bucketName) {
        try {
            boolean exists = minioClient.bucketExists(BucketExistsArgs.builder().bucket(bucketName).build());
            log.info("Bucket [{}] exists: {}", bucketName, exists);
            return exists;
        } catch (Exception e) {
            log.error("检查存储桶是否存在失败，bucketName: {}", bucketName, e);
            return false;
        }
    }

    /**
     * 创建存储桶
     *
     * @param bucketName 存储桶名称
     */
    public void createBucket(String bucketName) {
        try {
            boolean exists = bucketExists(bucketName);
            if (!exists) {
                minioClient.makeBucket(MakeBucketArgs.builder().bucket(bucketName).build());
                log.info("存储桶 [{}] 创建成功", bucketName);
            } else {
                log.info("存储桶 [{}] 已存在，无需创建", bucketName);
            }
        } catch (Exception e) {
            log.error("创建存储桶失败，bucketName: {}", bucketName, e);
            throw new RuntimeException("创建存储桶失败：" + e.getMessage(), e);
        }
    }

    /**
     * 上传文件到 MinIO
     *
     * @param bucketName 存储桶名称
     * @param objectName 文件在 MinIO 中的对象名称（例如 folder/file.jpg）
     * @param file       MultipartFile 文件对象
     * @return 文件访问的 URL（如果配置了外网可访问的 endpoint，则可能是真实 URL）
     * @throws Exception
     */
    public String uploadFile(String bucketName, String objectName, MultipartFile file) throws Exception {
        try (InputStream inputStream = file.getInputStream()) {
            // 确保存储桶存在
            createBucket(bucketName);

            // 上传文件
            minioClient.putObject(
                    PutObjectArgs.builder()
                            .bucket(bucketName)
                            .object(objectName)
                            .stream(inputStream, file.getSize(), -1)
                            .contentType(file.getContentType())
                            .build());

            log.info("文件上传成功，bucket: {}, object: {}", bucketName, objectName);

            // 返回文件访问 URL（可通过 getObjectUrl 方法获取）
            return getObjectUrl(bucketName, objectName);
        } catch (Exception e) {
            log.error("文件上传失败，bucket: {}, object: {}", bucketName, objectName, e);
            throw new RuntimeException("文件上传失败：" + e.getMessage(), e);
        }
    }

    /**
     * 上传字节数组到MinIO
     *
     * @param bucketName  存储桶名称
     * @param objectName  文件对象名称
     * @param data        字节数组
     * @param contentType 文件类型
     * @return 文件访问URL
     * @throws Exception
     */
    public String uploadBytes(String bucketName, String objectName, byte[] data, String contentType) throws Exception {
        try (InputStream inputStream = new java.io.ByteArrayInputStream(data)) {
            // 确保存储桶存在
            createBucket(bucketName);

            // 上传文件
            minioClient.putObject(
                    PutObjectArgs.builder()
                            .bucket(bucketName)
                            .object(objectName)
                            .stream(inputStream, data.length, -1)
                            .contentType(contentType)
                            .build());

            log.info("字节数组上传成功，bucket: {}, object: {}, size: {} bytes", bucketName, objectName, data.length);

            // 返回文件访问 URL
            return getObjectUrl(bucketName, objectName);
        } catch (Exception e) {
            log.error("字节数组上传失败，bucket: {}, object: {}", bucketName, objectName, e);
            throw new RuntimeException("字节数组上传失败：" + e.getMessage(), e);
        }
    }

    /**
     * 下载文件（返回 InputStream）
     *
     * @param bucketName 存储桶名称
     * @param objectName 文件对象名称
     * @return 文件输入流
     * @throws Exception
     */
    public InputStream downloadFile(String bucketName, String objectName) throws Exception {
        try {
            GetObjectResponse response = minioClient.getObject(
                    GetObjectArgs.builder()
                            .bucket(bucketName)
                            .object(objectName)
                            .build());
            log.info("文件下载成功，bucket: {}, object: {}", bucketName, objectName);
            return response;
        } catch (Exception e) {
            log.error("文件下载失败，bucket: {}, object: {}", bucketName, objectName, e);
            throw new RuntimeException("文件下载失败：" + e.getMessage(), e);
        }
    }

    /**
     * 删除文件
     *
     * @param bucketName 存储桶名称
     * @param objectName 文件对象名称
     */
    public void deleteFile(String bucketName, String objectName) {
        try {
            minioClient.removeObject(
                    RemoveObjectArgs.builder()
                            .bucket(bucketName)
                            .object(objectName)
                            .build());
            log.info("文件删除成功，bucket: {}, object: {}", bucketName, objectName);
        } catch (Exception e) {
            log.error("文件删除失败，bucket: {}, object: {}", bucketName, objectName, e);
            throw new RuntimeException("文件删除失败：" + e.getMessage(), e);
        }
    }

    /**
     * 获取文件访问 URL（适用于公网或配置了跨域访问的 MinIO）
     *
     * @param bucketName 存储桶名称
     * @param objectName 文件对象名称
     * @return 文件的访问 URL
     */
    public String getObjectUrl(String bucketName, String objectName) {
        try {
            // 获取对象的 URL（默认是永久的，如果 MinIO 配置允许外网访问的话）
            String url = minioClient.getPresignedObjectUrl(
                    GetPresignedObjectUrlArgs.builder()
                            .method(Method.GET)
                            .bucket(bucketName)
                            .object(objectName)
                            .expiry((int) Duration.ofDays(7).getSeconds()) // URL 7天内有效，可根据需要调整
                            .build());
            log.info("获取文件访问 URL 成功，URL: {}", url);
            return url;
        } catch (Exception e) {
            log.error("获取文件 URL 失败，bucket: {}, object: {}", bucketName, objectName, e);
            throw new RuntimeException("获取文件 URL 失败：" + e.getMessage(), e);
        }
    }

    /**
     * 获取文件临时访问 URL（带过期时间）
     *
     * @param bucketName 存储桶名称
     * @param objectName 文件对象名称
     * @param expires    过期时间（秒）
     * @return 临时 URL
     */
    public String getTempFileUrl(String bucketName, String objectName, long expires) {
        try {
            String url = minioClient.getPresignedObjectUrl(
                    GetPresignedObjectUrlArgs.builder()
                            .method(Method.GET)
                            .bucket(bucketName)
                            .object(objectName)
                            .expiry((int) expires)
                            .build());
            return url;
        } catch (Exception e) {
            log.error("获取临时文件 URL 失败，bucket: {}, object: {}", bucketName, objectName, e);
            throw new RuntimeException("获取临时文件 URL 失败：" + e.getMessage(), e);
        }
    }

    /**
     * 列出所有存储桶
     *
     * @return 存储桶列表
     */
    public List<Bucket> listBuckets() {
        try {
            return minioClient.listBuckets();
        } catch (Exception e) {
            log.error("获取存储桶列表失败", e);
            throw new RuntimeException("获取存储桶列表失败：" + e.getMessage(), e);
        }
    }

    /**
     * 列出存储桶中的所有对象
     *
     * @param bucketName 存储桶名称
     * @param prefix     对象名称前缀（可选）
     * @param recursive  是否递归列出子目录
     * @return 对象列表
     */
    public List<Item> listObjects(String bucketName, String prefix, boolean recursive) {
        try {
            ListObjectsArgs.Builder builder = ListObjectsArgs.builder()
                    .bucket(bucketName)
                    .recursive(recursive);

            if (prefix != null && !prefix.trim().isEmpty()) {
                builder.prefix(prefix);
            }

            Iterable<Result<Item>> results = minioClient.listObjects(builder.build());

            return StreamSupport.stream(results.spliterator(), false)
                    .map(result -> {
                        try {
                            return result.get();
                        } catch (Exception e) {
                            log.error("获取对象信息失败", e);
                            return null;
                        }
                    })
                    .filter(item -> item != null)
                    .collect(Collectors.toList());
        } catch (Exception e) {
            log.error("列出对象失败，bucket: {}, prefix: {}", bucketName, prefix, e);
            throw new RuntimeException("列出对象失败：" + e.getMessage(), e);
        }
    }

    /**
     * 获取对象的详细信息
     *
     * @param bucketName 存储桶名称
     * @param objectName 对象名称
     * @return 对象统计信息
     */
    public StatObjectResponse getObjectInfo(String bucketName, String objectName) {
        try {
            return minioClient.statObject(
                    StatObjectArgs.builder()
                            .bucket(bucketName)
                            .object(objectName)
                            .build());
        } catch (Exception e) {
            log.error("获取对象信息失败，bucket: {}, object: {}", bucketName, objectName, e);
            throw new RuntimeException("获取对象信息失败：" + e.getMessage(), e);
        }
    }

    /**
     * 批量删除对象
     *
     * @param bucketName  存储桶名称
     * @param objectNames 对象名称列表
     * @return 删除结果列表
     */
    public List<String> deleteObjects(String bucketName, List<String> objectNames) {
        try {
            List<DeleteObject> objects = objectNames.stream()
                    .map(DeleteObject::new)
                    .collect(Collectors.toList());

            Iterable<Result<DeleteError>> results = minioClient.removeObjects(
                    RemoveObjectsArgs.builder()
                            .bucket(bucketName)
                            .objects(objects)
                            .build());

            List<String> errors = new ArrayList<>();
            for (Result<DeleteError> result : results) {
                try {
                    DeleteError error = result.get();
                    errors.add("删除失败: " + error.objectName() + " - " + error.message());
                } catch (Exception e) {
                    log.error("处理删除结果失败", e);
                }
            }

            return errors;
        } catch (Exception e) {
            log.error("批量删除对象失败，bucket: {}", bucketName, e);
            throw new RuntimeException("批量删除对象失败：" + e.getMessage(), e);
        }
    }

    /**
     * 复制对象
     *
     * @param sourceBucket      源存储桶
     * @param sourceObject      源对象名称
     * @param destinationBucket 目标存储桶
     * @param destinationObject 目标对象名称
     */
    public void copyObject(String sourceBucket, String sourceObject,
            String destinationBucket, String destinationObject) {
        try {
            minioClient.copyObject(
                    CopyObjectArgs.builder()
                            .bucket(destinationBucket)
                            .object(destinationObject)
                            .source(CopySource.builder()
                                    .bucket(sourceBucket)
                                    .object(sourceObject)
                                    .build())
                            .build());
            log.info("对象复制成功，从 {}/{} 到 {}/{}",
                    sourceBucket, sourceObject, destinationBucket, destinationObject);
        } catch (Exception e) {
            log.error("复制对象失败，从 {}/{} 到 {}/{}",
                    sourceBucket, sourceObject, destinationBucket, destinationObject, e);
            throw new RuntimeException("复制对象失败：" + e.getMessage(), e);
        }
    }

    /**
     * 检查对象是否存在
     *
     * @param bucketName 存储桶名称
     * @param objectName 对象名称
     * @return 是否存在
     */
    public boolean objectExists(String bucketName, String objectName) {
        try {
            minioClient.statObject(
                    StatObjectArgs.builder()
                            .bucket(bucketName)
                            .object(objectName)
                            .build());
            return true;
        } catch (Exception e) {
            return false;
        }
    }

    /**
     * 获取存储桶的使用情况统计
     *
     * @param bucketName 存储桶名称
     * @return 统计信息Map
     */
    public java.util.Map<String, Object> getBucketStats(String bucketName) {
        try {
            List<Item> objects = listObjects(bucketName, null, true);

            long totalSize = 0;
            int fileCount = 0;
            int folderCount = 0;

            for (Item item : objects) {
                if (item.isDir()) {
                    folderCount++;
                } else {
                    fileCount++;
                    totalSize += item.size();
                }
            }

            java.util.Map<String, Object> stats = new java.util.HashMap<>();
            stats.put("bucketName", bucketName);
            stats.put("totalSize", totalSize);
            stats.put("fileCount", fileCount);
            stats.put("folderCount", folderCount);
            stats.put("totalObjects", objects.size());

            return stats;
        } catch (Exception e) {
            log.error("获取存储桶统计信息失败，bucket: {}", bucketName, e);
            throw new RuntimeException("获取存储桶统计信息失败：" + e.getMessage(), e);
        }
    }
}