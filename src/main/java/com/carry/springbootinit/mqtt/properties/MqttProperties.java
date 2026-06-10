package com.carry.springbootinit.mqtt.properties;

import lombok.Data;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.stereotype.Component;

/**
 * MQTT配置属性
 * 
 * @author ruoyi
 */
@Data
@Component
@ConfigurationProperties(prefix = "mqtt")
public class MqttProperties {

    /**
     * MQTT服务器地址
     */
    private String host;

    /**
     * 用户名
     */
    private String username;

    /**
     * 密码
     */
    private String password;

    /**
     * 客户端ID
     */
    private String clientId;

    /**
     * 连接超时时间（秒）
     */
    private int timeout;

    /**
     * 心跳间隔（秒）
     */
    private int keepalive;

    /**
     * 订阅主题1
     */
    private String topic1;

    /**
     * 订阅主题2
     */
    private String topic2;

    /**
     * 订阅主题3
     */
    private String topic3;

    /**
     * 订阅主题4
     */
    private String topic4;
}