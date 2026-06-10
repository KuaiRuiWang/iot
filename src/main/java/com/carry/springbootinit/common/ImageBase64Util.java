package com.carry.springbootinit.common;

import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.StringUtils;

import javax.imageio.ImageIO;
import java.awt.image.BufferedImage;
import java.io.*;
import java.util.Base64;

/**
 * 图片Base64编码工具类
 * 提供图片与Base64编码之间的相互转换功能
 */
@Slf4j
public class ImageBase64Util {

    /**
     * 图片转Base64编码
     *
     * @param imagePath 图片文件路径
     * @return Base64编码字符串，失败返回null
     */
    public static String imageToBase64(String imagePath) {
        if (StringUtils.isBlank(imagePath)) {
            log.error("图片路径不能为空");
            return null;
        }

        try (FileInputStream fileInputStream = new FileInputStream(imagePath)) {
            return inputStreamToBase64(fileInputStream);
        } catch (IOException e) {
            log.error("读取图片文件失败，路径: {}", imagePath, e);
            return null;
        }
    }

    /**
     * 图片文件转Base64编码
     *
     * @param imageFile 图片文件对象
     * @return Base64编码字符串，失败返回null
     */
    public static String imageToBase64(File imageFile) {
        if (imageFile == null || !imageFile.exists() || !imageFile.isFile()) {
            log.error("图片文件不存在或不是有效文件");
            return null;
        }

        try (FileInputStream fileInputStream = new FileInputStream(imageFile)) {
            return inputStreamToBase64(fileInputStream);
        } catch (IOException e) {
            log.error("读取图片文件失败，文件: {}", imageFile.getAbsolutePath(), e);
            return null;
        }
    }

    /**
     * 输入流转Base64编码
     *
     * @param inputStream 输入流
     * @return Base64编码字符串，失败返回null
     */
    public static String inputStreamToBase64(InputStream inputStream) {
        if (inputStream == null) {
            log.error("输入流不能为空");
            return null;
        }

        try (ByteArrayOutputStream byteArrayOutputStream = new ByteArrayOutputStream()) {
            byte[] buffer = new byte[1024];
            int bytesRead;
            while ((bytesRead = inputStream.read(buffer)) != -1) {
                byteArrayOutputStream.write(buffer, 0, bytesRead);
            }
            byte[] imageBytes = byteArrayOutputStream.toByteArray();
            return Base64.getEncoder().encodeToString(imageBytes);
        } catch (IOException e) {
            log.error("输入流转Base64失败", e);
            return null;
        }
    }

    /**
     * Base64编码转图片文件
     *
     * @param base64String Base64编码字符串
     * @param outputPath   输出图片文件路径
     * @param formatName   图片格式名称（如：jpg、png、gif等）
     * @return 转换是否成功
     */
    public static boolean base64ToImage(String base64String, String outputPath, String formatName) {
        if (StringUtils.isBlank(base64String)) {
            log.error("Base64字符串不能为空");
            return false;
        }
        if (StringUtils.isBlank(outputPath)) {
            log.error("输出路径不能为空");
            return false;
        }
        if (StringUtils.isBlank(formatName)) {
            log.error("图片格式不能为空");
            return false;
        }

        try {
            // 移除Base64前缀（如果存在）
            String cleanBase64 = cleanBase64String(base64String);

            // 解码Base64字符串
            byte[] imageBytes = Base64.getDecoder().decode(cleanBase64);

            // 创建输出目录（如果不存在）
            File outputFile = new File(outputPath);
            File parentDir = outputFile.getParentFile();
            if (parentDir != null && !parentDir.exists()) {
                boolean created = parentDir.mkdirs();
                if (!created) {
                    log.error("创建输出目录失败: {}", parentDir.getAbsolutePath());
                    return false;
                }
            }

            // 将字节数组转换为BufferedImage
            try (ByteArrayInputStream byteArrayInputStream = new ByteArrayInputStream(imageBytes)) {
                BufferedImage bufferedImage = ImageIO.read(byteArrayInputStream);
                if (bufferedImage == null) {
                    log.error("Base64字符串不是有效的图片数据");
                    return false;
                }

                // 写入图片文件
                boolean success = ImageIO.write(bufferedImage, formatName, outputFile);
                if (success) {
                    log.info("Base64转图片成功，输出路径: {}", outputPath);
                } else {
                    log.error("写入图片文件失败，可能不支持的格式: {}", formatName);
                }
                return success;
            }
        } catch (IllegalArgumentException e) {
            log.error("Base64字符串格式错误", e);
            return false;
        } catch (IOException e) {
            log.error("Base64转图片失败，输出路径: {}", outputPath, e);
            return false;
        }
    }

    /**
     * Base64编码转字节数组
     *
     * @param base64String Base64编码字符串
     * @return 字节数组，失败返回null
     */
    public static byte[] base64ToBytes(String base64String) {
        if (StringUtils.isBlank(base64String)) {
            log.error("Base64字符串不能为空");
            return null;
        }

        try {
            String cleanBase64 = cleanBase64String(base64String);
            return Base64.getDecoder().decode(cleanBase64);
        } catch (IllegalArgumentException e) {
            log.error("Base64字符串格式错误", e);
            return null;
        }
    }

    /**
     * 字节数组转Base64编码
     *
     * @param bytes 字节数组
     * @return Base64编码字符串，失败返回null
     */
    public static String bytesToBase64(byte[] bytes) {
        if (bytes == null || bytes.length == 0) {
            log.error("字节数组不能为空");
            return null;
        }

        try {
            return Base64.getEncoder().encodeToString(bytes);
        } catch (Exception e) {
            log.error("字节数组转Base64失败", e);
            return null;
        }
    }

    /**
     * 获取带前缀的Base64字符串（用于HTML img标签的src属性）
     *
     * @param base64String Base64编码字符串
     * @param mimeType     MIME类型（如：image/jpeg、image/png等）
     * @return 带前缀的Base64字符串
     */
    public static String getBase64DataUrl(String base64String, String mimeType) {
        if (StringUtils.isBlank(base64String)) {
            log.error("Base64字符串不能为空");
            return null;
        }
        if (StringUtils.isBlank(mimeType)) {
            mimeType = "image/jpeg"; // 默认MIME类型
        }

        String cleanBase64 = cleanBase64String(base64String);
        return String.format("data:%s;base64,%s", mimeType, cleanBase64);
    }

    /**
     * 清理Base64字符串，移除可能存在的前缀
     *
     * @param base64String 原始Base64字符串
     * @return 清理后的Base64字符串
     */
    private static String cleanBase64String(String base64String) {
        if (StringUtils.isBlank(base64String)) {
            return base64String;
        }

        // 移除data:image/xxx;base64,前缀
        if (base64String.startsWith("data:")) {
            int commaIndex = base64String.indexOf(",");
            if (commaIndex != -1 && commaIndex < base64String.length() - 1) {
                return base64String.substring(commaIndex + 1);
            }
        }

        return base64String.trim();
    }

    /**
     * 验证Base64字符串是否为有效的图片数据
     *
     * @param base64String Base64编码字符串
     * @return 是否为有效的图片数据
     */
    public static boolean isValidImageBase64(String base64String) {
        if (StringUtils.isBlank(base64String)) {
            return false;
        }

        try {
            String cleanBase64 = cleanBase64String(base64String);
            byte[] imageBytes = Base64.getDecoder().decode(cleanBase64);

            try (ByteArrayInputStream byteArrayInputStream = new ByteArrayInputStream(imageBytes)) {
                BufferedImage bufferedImage = ImageIO.read(byteArrayInputStream);
                return bufferedImage != null;
            }
        } catch (Exception e) {
            log.debug("Base64字符串不是有效的图片数据", e);
            return false;
        }
    }

    /**
     * 获取图片的Base64编码大小（字节）
     *
     * @param base64String Base64编码字符串
     * @return 图片大小（字节），失败返回-1
     */
    public static long getImageSizeFromBase64(String base64String) {
        if (StringUtils.isBlank(base64String)) {
            return -1;
        }

        try {
            String cleanBase64 = cleanBase64String(base64String);
            byte[] imageBytes = Base64.getDecoder().decode(cleanBase64);
            return imageBytes.length;
        } catch (Exception e) {
            log.error("获取Base64图片大小失败", e);
            return -1;
        }
    }
}