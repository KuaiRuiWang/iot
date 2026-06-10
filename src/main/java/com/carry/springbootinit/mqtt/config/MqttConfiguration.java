package com.carry.springbootinit.mqtt.config;

import com.carry.springbootinit.model.entity.Device;
import com.carry.springbootinit.mqtt.client.MyMQTTClient;
import com.carry.springbootinit.mqtt.properties.MqttProperties;
import com.carry.springbootinit.service.IDeviceService;
import jakarta.annotation.Resource;
import org.eclipse.paho.client.mqttv3.MqttException;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.CommandLineRunner;
import org.springframework.context.annotation.Configuration;

import java.util.List;

/**
 * MQTT配置类
 * 
 * @author ruoyi
 */
@Configuration
public class MqttConfiguration implements CommandLineRunner {

    private static final Logger logger = LoggerFactory.getLogger(MqttConfiguration.class);

    @Resource
    private IDeviceService deviceService;

    @Autowired
    private MqttProperties mqttProperties;

    @Autowired
    private MyMQTTClient myMQTTClient;

    /**
     * 应用启动后自动连接MQTT并订阅主题
     */
    @Override
    public void run(String... args) throws Exception {
        try {
            // 初始化MQTT客户端
            myMQTTClient.init(
                mqttProperties.getHost(),
                mqttProperties.getUsername(),
                mqttProperties.getPassword(),
                mqttProperties.getClientId(),
                mqttProperties.getTimeout(),
                mqttProperties.getKeepalive()
            );

            // 连接MQTT服务器
            myMQTTClient.connect();

            // 订阅配置的主题
            subscribeTopics();

            logger.info("MQTT客户端初始化完成");
        } catch (Exception e) {
            logger.error("MQTT客户端初始化失败: {}", e.getMessage(), e);
        }
    }

    /**
     * 订阅配置的主题
     */
    public void subscribeTopics() {
        List<String> topicList = deviceService.list().stream().map(Device::getTopic).toList();
        topicList.forEach(topic -> {
            try {
                myMQTTClient.subscribe(topic);
            } catch (MqttException e) {
                logger.error("订阅MQTT主题失败: {}", e.getMessage(), e);
            }
        });
        try {
            if (mqttProperties.getTopic1() != null && !mqttProperties.getTopic1().isEmpty()) {
                myMQTTClient.subscribe(mqttProperties.getTopic1());
            }
            if (mqttProperties.getTopic2() != null && !mqttProperties.getTopic2().isEmpty()) {
                myMQTTClient.subscribe(mqttProperties.getTopic2());
            }
            if (mqttProperties.getTopic3() != null && !mqttProperties.getTopic3().isEmpty()) {
                myMQTTClient.subscribe(mqttProperties.getTopic3());
            }
            if (mqttProperties.getTopic4() != null && !mqttProperties.getTopic4().isEmpty()) {
                myMQTTClient.subscribe(mqttProperties.getTopic4());
            }
        } catch (MqttException e) {
            logger.error("订阅MQTT主题失败: {}", e.getMessage(), e);
        }
    }
}