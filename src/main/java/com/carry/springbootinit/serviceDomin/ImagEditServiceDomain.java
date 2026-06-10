package com.carry.springbootinit.serviceDomin;

import cn.hutool.http.HttpRequest;
import com.alibaba.dashscope.aigc.multimodalconversation.MultiModalConversation;
import com.alibaba.dashscope.aigc.multimodalconversation.MultiModalConversationParam;
import com.alibaba.dashscope.aigc.multimodalconversation.MultiModalConversationResult;
import com.alibaba.dashscope.common.MultiModalMessage;
import com.alibaba.dashscope.common.Role;
import com.alibaba.dashscope.exception.NoApiKeyException;
import com.alibaba.dashscope.exception.UploadFileException;
import com.alibaba.dashscope.utils.JsonUtils;
import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.google.gson.JsonArray;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.carry.springbootinit.common.ImageBase64Util;
import com.carry.springbootinit.common.MinioUtil;
import com.carry.springbootinit.model.dto.imageEdit.ImageEditQueryRequest;
import com.carry.springbootinit.model.entity.Device;
import com.carry.springbootinit.model.entity.ImageEdit;
import com.carry.springbootinit.model.entity.Region;
import com.carry.springbootinit.service.IDeviceService;
import com.carry.springbootinit.service.IImagEditService;
import com.carry.springbootinit.service.IRegionService;
import jakarta.annotation.Resource;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import cn.hutool.core.img.ImgUtil;

import java.awt.*;
import java.io.*;
import java.net.URL;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.*;
import java.util.List;

@Service
@Slf4j
public class ImagEditServiceDomain {

    private final MinioUtil minioUtil;

    @Resource
    private IImagEditService imagEditService;

    @Resource
    private IDeviceService deviceService;

    @Resource
    private IRegionService regionService;

    @Value("${minio.publicUrl}")
    private String minioPublicUrl;

    public ImagEditServiceDomain(MinioUtil minioUtil) {
        this.minioUtil = minioUtil;
    }

    /**
     * 根据Base64编码判断图片格式
     * 
     * @param base64Data Base64编码的图片数据
     * @return 图片格式（如：jpg, png, gif等）
     */
    private String detectImageFormat(String base64Data) {
        try {
            // 移除Base64前缀（如果存在）
            String cleanBase64 = base64Data;
            if (base64Data.contains(",")) {
                cleanBase64 = base64Data.split(",")[1];
            }

            // 解码Base64获取字节数组
            byte[] imageBytes = Base64.getDecoder().decode(cleanBase64);

            // 检查文件头魔数来判断图片格式
            if (imageBytes.length >= 8) {
                // PNG格式：89 50 4E 47 0D 0A 1A 0A
                if (imageBytes[0] == (byte) 0x89 && imageBytes[1] == 0x50 &&
                        imageBytes[2] == 0x4E && imageBytes[3] == 0x47) {
                    return "png";
                }
                // JPEG格式：FF D8 FF
                if (imageBytes[0] == (byte) 0xFF && imageBytes[1] == (byte) 0xD8 &&
                        imageBytes[2] == (byte) 0xFF) {
                    return "jpg";
                }
                // GIF格式：47 49 46 38
                if (imageBytes[0] == 0x47 && imageBytes[1] == 0x49 &&
                        imageBytes[2] == 0x46 && imageBytes[3] == 0x38) {
                    return "gif";
                }
                // BMP格式：42 4D
                if (imageBytes[0] == 0x42 && imageBytes[1] == 0x4D) {
                    return "bmp";
                }
                // WebP格式：52 49 46 46 ... 57 45 42 50
                if (imageBytes.length >= 12 && imageBytes[0] == 0x52 && imageBytes[1] == 0x49 &&
                        imageBytes[2] == 0x46 && imageBytes[3] == 0x46 &&
                        imageBytes[8] == 0x57 && imageBytes[9] == 0x45 &&
                        imageBytes[10] == 0x42 && imageBytes[11] == 0x50) {
                    return "webp";
                }
            }

            // 默认返回jpg格式
            return "jpeg";
        } catch (Exception e) {
            log.warn("检测图片格式失败，使用默认格式jpg", e);
            return "jpeg";
        }
    }

    public void fromMqttToMinioUploadImageByBase64(String topic, String payload) {
        ImageEdit imageEdit = new ImageEdit();
        Device device = deviceService.getOne(
                new QueryWrapper<Device>().eq("topic", topic));
        if (device != null) {
            imageEdit.setDeviceId(device.getId());
            Region region = regionService.getById(device.getRegionId());
            String deviceInfo = region.getProvince() + "-" + region.getCity() + "-" + region.getArea();
            if (region.getStreet() != null) {
                deviceInfo += "-" + region.getStreet();
            }
            deviceInfo += region.getName() + "-" + "-" + device.getName();
            imageEdit.setDeviceInfo(deviceInfo);
        } else {
            imageEdit.setDeviceId(null);
            imageEdit.setDeviceInfo(null);
        }

        try {
            // 检测图片格式
            String format = detectImageFormat(payload);

            // 移除Base64前缀（如果存在）
            String cleanBase64 = payload;
            if (payload.contains(",")) {
                cleanBase64 = payload.split(",")[1];
            }

            // 解码Base64获取字节数组
            byte[] imageBytes = Base64.getDecoder().decode(cleanBase64);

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
            imageEdit.setOriginalImageUrl(accessUrl);
            imageEdit.setMarkedImageUrl(null);
            imagEditService.save(imageEdit);
            log.info("Base64转图片上传成功，文件名: {}, 格式: {}, 大小: {} bytes, URL: {}",
                    fileName, format, imageBytes.length, accessUrl);
        } catch (Exception e) {
            log.error("Base64转图片上传失败 - 主题: {}, 错误: {}", topic, e.getMessage(), e);
            // 不抛出异常，避免影响MQTT连接稳定性
        }
    }

    public Page<ImageEdit> getImageEditListByPage(ImageEditQueryRequest imageEditQueryRequest) {
        // 确保分页参数有效，如果为0或负数则使用默认值
        long current = imageEditQueryRequest.getCurrent() > 0 ? imageEditQueryRequest.getCurrent() : 1;
        long size = imageEditQueryRequest.getPageSize() > 0 ? imageEditQueryRequest.getPageSize() : 10;

        QueryWrapper<ImageEdit> queryWrapper = getQueryWrapper(imageEditQueryRequest);
        queryWrapper.orderByDesc("createdTime");
        
        Page<ImageEdit> result = imagEditService.page(new Page<>(current, size), queryWrapper);
        log.info("分页查询图片标注完成，当前页: {}, 页大小: {}, 总记录数: {}, 查询到数据: {} 条", 
                current, size, result.getTotal(), result.getRecords().size());
        
        return result;
    }

    /**
     * 构建查询条件
     */
    private QueryWrapper<ImageEdit> getQueryWrapper(ImageEditQueryRequest imageEditQueryRequest) {
        QueryWrapper<ImageEdit> queryWrapper = new QueryWrapper<>();

        Long id = imageEditQueryRequest.getId();
        Long deviceId = imageEditQueryRequest.getDeviceId();
        String deviceInfo = imageEditQueryRequest.getDeviceInfo();

        // 根据ID查询
        queryWrapper.eq(id != null, "id", id);
        // 根据设备ID查询
        queryWrapper.eq(deviceId != null, "deviceId", deviceId);
        // 根据设备信息模糊查询
        queryWrapper.like(deviceInfo != null && !deviceInfo.trim().isEmpty(), "deviceInfo", deviceInfo);

        return queryWrapper;
    }



    @Value("${spring.ai.openai.api-key}")
    private String apiKey;

    public String imagEditByGwenVl(Long id) throws NoApiKeyException, UploadFileException {
        ImageEdit imageEdit = imagEditService.getById(id);
        String originalImageUrl = imageEdit.getOriginalImageUrl();
        
        // 从URL下载图片并转换为base64
        String base64 = downloadImageAndEncodeToBase64(originalImageUrl);
        
        MultiModalConversation conv = new MultiModalConversation();
        MultiModalMessage userMessage = MultiModalMessage.builder().role(Role.USER.getValue())
                .content(Arrays.asList(
                        Collections.singletonMap("image", base64),
                        Collections.singletonMap("text", "将图中有什么东西")
                )).build();
        Map<String, Object> parameters = new HashMap<>();
        parameters.put("watermark", true);
        parameters.put("negative_prompt", "");
        MultiModalConversationParam param = MultiModalConversationParam.builder()
                .apiKey(apiKey)
                .model("qwen-vl-max-2025-08-13")
                .messages(Collections.singletonList(userMessage))
                .parameters(parameters)
                .build();
        MultiModalConversationResult result = conv.call(param);
        System.out.println(JsonUtils.toJson(result));
        
        // 获取AI分析结果 - 提取text内容
        String aiResult = getAiResult(result);

        log.info("提取的AI文本结果: {}", aiResult);
        
        // 检查AI结果是否为空
        if (aiResult == null || aiResult.trim().isEmpty()) {
            log.warn("AI分析结果为空，使用默认文本");
            aiResult = "AI分析完成";
        }
        
        try {
            // 下载原始图片到临时文件
            String tempDir = System.getProperty("java.io.tmpdir");
            String originalFileName = "original_" + System.currentTimeMillis() + ".jpg";
            String resultFileName = "result_" + System.currentTimeMillis() + ".png";
            File originalFile = new File(tempDir, originalFileName);
            File resultFile = new File(tempDir, resultFileName);
            
            // 下载图片到本地临时文件
            log.info("开始下载原始图片: {}", originalImageUrl);
            URL url = new URL(originalImageUrl);
            try (InputStream inputStream = url.openStream();
                 FileOutputStream outputStream = new FileOutputStream(originalFile)) {
                byte[] buffer = new byte[1024];
                int bytesRead;
                while ((bytesRead = inputStream.read(buffer)) != -1) {
                    outputStream.write(buffer, 0, bytesRead);
                }
            }
            
            log.info("原始图片下载完成，文件大小: {} bytes, 路径: {}", originalFile.length(), originalFile.getAbsolutePath());
            
            // 检查原始文件是否存在且有内容
            if (!originalFile.exists() || originalFile.length() == 0) {
                throw new RuntimeException("原始图片下载失败或文件为空");
            }
            
            // 使用ImgUtil在图片上添加文字
            // 处理AI结果文本，超过20字符换行
            String processedText = aiResult;
            if (processedText.length() > 20) {
                StringBuilder sb = new StringBuilder();
                int lineLength = 10;
                for (int i = 0; i < processedText.length(); i += lineLength) {
                    int endIndex = Math.min(i + lineLength, processedText.length());
                    sb.append(processedText.substring(i, endIndex));
                    if (endIndex < processedText.length()) {
                        sb.append("\n");
                    }
                }
                processedText = sb.toString();
            }
            
            log.info("准备在图片上添加文字: [{}]", processedText);
            log.info("原始文件路径: {}", originalFile.getAbsolutePath());
            log.info("结果文件路径: {}", resultFile.getAbsolutePath());
            
            try {
                // 尝试使用更简单和明显的参数
                ImgUtil.pressText(
                    originalFile,
                    resultFile,
                    processedText.toString(), // AI分析结果作为水印文字
                    Color.BLACK, // 改为黑色文字
                    new Font("黑体", Font.BOLD, 10), // 使用Arial字体，增大字号
                    -30, // x坐标修正值（向右偏移50像素）
                    20, // y坐标修正值（向下偏移50像素）
                    1.0f // 完全不透明
                );
                log.info("ImgUtil.pressText调用成功");
            } catch (Exception e) {
                log.error("ImgUtil.pressText调用失败: {}", e.getMessage(), e);
                throw new RuntimeException("图片文字添加失败: " + e.getMessage());
            }
            
            log.info("文字添加完成，输出文件: {}", resultFile.getAbsolutePath());
            
            // 检查结果文件是否生成成功
            if (!resultFile.exists() || resultFile.length() == 0) {
                throw new RuntimeException("图片文字添加失败，结果文件未生成或为空");
            }
            
            log.info("结果文件生成成功，文件大小: {} bytes", resultFile.length());
            
            // 上传处理后的图片到MinIO
            String bucketName = "iot";
            String objectName = "processed/" + resultFileName;
            
            // 读取文件为字节数组并上传
            byte[] fileBytes = Files.readAllBytes(resultFile.toPath());
            minioUtil.uploadBytes(bucketName, objectName, fileBytes, "image/png");
            
            // 构建访问URL
            String processedImageUrl = minioPublicUrl + "/" + bucketName + "/" + objectName;
            
            // 更新数据库记录
            imageEdit.setMarkedImageUrl(processedImageUrl);
            imagEditService.updateById(imageEdit);
            
            // 清理临时文件
            originalFile.delete();
            resultFile.delete();
            
            return processedImageUrl;
            
        } catch (IOException e) {
            log.error("图片处理失败", e);
            throw new RuntimeException("图片处理失败: " + e.getMessage());
        } catch (Exception e) {
            throw new RuntimeException(e);
        }
    }

    private static String getAiResult(MultiModalConversationResult result) {
        String aiResult = "";
        try {
            if (result.getOutput() != null &&
                result.getOutput().getChoices() != null &&
                !result.getOutput().getChoices().isEmpty() &&
                result.getOutput().getChoices().get(0).getMessage() != null &&
                result.getOutput().getChoices().get(0).getMessage().getContent() != null &&
                !result.getOutput().getChoices().get(0).getMessage().getContent().isEmpty()) {

                // 提取第一个content中的text内容
                var content = result.getOutput().getChoices().get(0).getMessage().getContent().get(0);
                if (content.containsKey("text")) {
                    aiResult = content.get("text").toString();
                }
            }
        } catch (Exception e) {
            log.error("提取AI分析结果失败: {}", e.getMessage());
        }
        return aiResult;
    }

    /**
     * 从URL下载图片并转换为Base64字符串
     * @param imageUrl 图片URL
     * @return Base64字符串，格式为 data:{MIME_type};base64,{base64_data}
     */
    public static String downloadImageAndEncodeToBase64(String imageUrl) {
        try {
            URL url = new URL(imageUrl);
            try (InputStream inputStream = url.openStream()) {
                byte[] imageBytes = inputStream.readAllBytes();
                
                // 根据URL扩展名或内容检测MIME类型
                String mimeType = "image/jpeg"; // 默认MIME类型
                String lowerUrl = imageUrl.toLowerCase();
                if (lowerUrl.endsWith(".png")) {
                    mimeType = "image/png";
                } else if (lowerUrl.endsWith(".gif")) {
                    mimeType = "image/gif";
                } else if (lowerUrl.endsWith(".webp")) {
                    mimeType = "image/webp";
                } else if (lowerUrl.endsWith(".bmp")) {
                    mimeType = "image/bmp";
                }
                
                String encodedString = Base64.getEncoder().encodeToString(imageBytes);
                return "data:" + mimeType + ";base64," + encodedString;
            }
        } catch (IOException e) {
            throw new IllegalArgumentException("无法下载或处理图片: " + imageUrl, e);
        }
    }

    /**
     * 将文件编码为Base64字符串
     * @param filePath 文件路径
     * @return Base64字符串，格式为 data:{MIME_type};base64,{base64_data}
     */
    public static String encodeFile(String filePath) {
        Path path = Paths.get(filePath);
        if (!Files.exists(path)) {
            throw new IllegalArgumentException("文件不存在: " + filePath);
        }
        // 检测MIME类型
        String mimeType = null;
        try {
            mimeType = Files.probeContentType(path);
        } catch (IOException e) {
            throw new IllegalArgumentException("无法检测文件类型: " + filePath);
        }
        if (mimeType == null || !mimeType.startsWith("image/")) {
            throw new IllegalArgumentException("不支持或无法识别的图像格式");
        }
        // 读取文件内容并编码
        byte[] fileBytes = null;
        try{
            fileBytes = Files.readAllBytes(path);
        } catch (IOException e) {
            throw new IllegalArgumentException("无法读取文件内容: " + filePath);
        }

        String encodedString = Base64.getEncoder().encodeToString(fileBytes);
        return "data:" + mimeType + ";base64," + encodedString;
    }

    public String imagEditByApi(String url, String base64,Long id) {
        HashMap<String, String> paramMap = new HashMap<>();
        paramMap.put("image", base64);
        String toJson = JsonUtils.toJson(paramMap);
        String body = HttpRequest.post(url)
                .body(toJson)
                .execute().body();
        JsonObject jsonObject = JsonUtils.parse(body);
        JsonArray inference_results = jsonObject.getAsJsonArray("inference_results");
        List<JsonElement> jsonElements = inference_results.asList();
        int size = jsonElements.size();
        ImageEdit imageEdit = imagEditService.getById(id);
        String marked = "已标注"+size+"个人";
        imageEdit.setMarked(marked);
        imagEditService.updateById(imageEdit);
        String image = jsonObject.get("processed_image").toString();
        String substring = image.substring(1, image.length() - 1);

        // 定义文件路径
        String tempDir = System.getProperty("java.io.tmpdir");
        String imageFormat = detectImageFormat(substring);
        long timestamp = System.currentTimeMillis();
        File originalFile = new File(tempDir, "original_" + timestamp + "." + imageFormat);
        // 将base64转换为图片文件
        boolean toImage = ImageBase64Util.base64ToImage(substring, originalFile.getAbsolutePath(), imageFormat);
        String bucketName = "iot";
        String objectName = "original_" + timestamp + "." + imageFormat;
        // 读取文件为字节数组并上传到MinIO
        try {
            byte[] fileBytes = Files.readAllBytes(originalFile.toPath());
            String contentType = "image/" + imageFormat.toLowerCase();
            minioUtil.uploadBytes(bucketName, objectName,fileBytes, contentType);
            // 构建访问URL
            return minioPublicUrl + "/" + bucketName + "/" + objectName;
        } catch (Exception e) {
            log.error("读取文件失败: {}", e.getMessage(), e);
            throw new RuntimeException("文件上传失败: " + e.getMessage(), e);
        }
    }

    /**
     * 处理图片并添加文字的封装方法
     *
     * @param base64 原始图片的base64编码
     * @param text 要添加的文字内容
     * @param color 文字颜色
     * @param font 文字字体
     * @param x 文字x坐标
     * @param y 文字y坐标
     * @param alpha 文字透明度
     * @return 处理后的图片base64编码
     */
    private String processImageWithText(String base64, String text, Color color, Font font, int x, int y, float alpha) {
        // 检测base64图片格式
        String imageFormat = detectImageFormat(base64);
        if (imageFormat == null) {
            log.error("无法检测图片格式或格式不支持");
            return "无法检测图片格式或格式不支持";
        }

        // 定义文件路径
        String tempDir = System.getProperty("java.io.tmpdir");
        long timestamp = System.currentTimeMillis();
        File originalFile = new File(tempDir, "original_" + timestamp + "." + imageFormat);
        File resultFile = new File(tempDir, "result_" + timestamp + "." + imageFormat);

        try {
            // 将base64转换为图片文件
            boolean toImage = ImageBase64Util.base64ToImage(base64, originalFile.getAbsolutePath(), imageFormat);

            if (!toImage) {
                log.error("Base64转图片失败");
                return "Base64转图片失败";
            }

            // 添加自定义文字（支持多行）
            addMultiLineTextToImage(originalFile, resultFile, text, color, font, x, y, alpha);

            // 将结果图片转换为base64返回
            String resultBase64 = ImageBase64Util.imageToBase64(resultFile);

            return resultBase64 != null ? resultBase64 : "处理失败";

        } catch (IOException e) {
            log.error("添加文字到图片失败: {}", e.getMessage());
            return "添加文字到图片失败: " + e.getMessage();
        } finally {
            // 清理临时文件
            if (originalFile.exists()) {
                boolean deleted = originalFile.delete();
                if (!deleted) {
                    log.warn("临时文件删除失败: {}", originalFile.getAbsolutePath());
                }
            }
            if (resultFile.exists()) {
                boolean deleted = resultFile.delete();
                if (!deleted) {
                    log.warn("临时文件删除失败: {}", resultFile.getAbsolutePath());
                }
            }
        }
    }


    /**
     * 处理文本以适合在图片上显示
     * 超过20字符时自动换行
     */
    private String processTextForDisplay(String text) {
        if (text.length() > 20) {
            StringBuilder sb = new StringBuilder();
            int lineLength = 20;
            for (int i = 0; i < text.length(); i += lineLength) {
                int endIndex = Math.min(i + lineLength, text.length());
                sb.append(text.substring(i, endIndex));
                if (endIndex < text.length()) {
                    sb.append("\n");
                }
            }
            return sb.toString();
        }
        return text;
    }

    /**
     * 在图片上添加多行文字
     * 支持\n换行符的处理
     */
    private void addMultiLineTextToImage(File sourceFile, File destFile, String text,
                                         Color color, Font font, int x, int y, float alpha) throws IOException {
        // 按换行符分割文本
        String[] lines = text.split("\n");

        // 如果只有一行，直接使用ImgUtil.pressText
        if (lines.length == 1) {
            ImgUtil.pressText(sourceFile, destFile, text, color, font, x, y, alpha);
            return;
        }

        // 多行文本处理
        File tempFile = sourceFile;
        int lineHeight = font.getSize() + 5; // 行间距

        for (int i = 0; i < lines.length; i++) {
            File outputFile = (i == lines.length - 1) ? destFile :
                    new File(System.getProperty("java.io.tmpdir"), "temp_line_" + i + "_" + System.currentTimeMillis() + ".png");

            // 计算当前行的y坐标
            int currentY = y + (i * lineHeight);

            // 添加当前行文字
            ImgUtil.pressText(tempFile, outputFile, lines[i], color, font, x, currentY, alpha);

            // 如果不是最后一行，删除临时文件并更新tempFile
            if (i < lines.length - 1) {
                if (tempFile != sourceFile) {
                    tempFile.delete();
                }
                tempFile = outputFile;
            }
        }
    }


    public String imagEditByApiById(Long id) {
        String url = "http://127.0.0.1:5000/infer";
        ImageEdit imageEdit = imagEditService.getById(id);
        String toBase64 = downloadImageAndEncodeToBase64(imageEdit.getOriginalImageUrl());
        String markedImageUrl = imagEditByApi(url, toBase64,id);
        imagEditService.updateById(imageEdit.setMarkedImageUrl(markedImageUrl));
        return markedImageUrl;
    }
}
