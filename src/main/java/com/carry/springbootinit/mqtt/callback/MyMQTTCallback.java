package com.carry.springbootinit.mqtt.callback;

import com.carry.springbootinit.common.ImageBase64Util;
import com.carry.springbootinit.mqtt.config.MqttConfiguration;
import com.carry.springbootinit.mqtt.service.DeviceMqttService;
import com.carry.springbootinit.serviceDomin.ImagEditServiceDomain;
import jakarta.annotation.Resource;
import org.eclipse.paho.client.mqttv3.IMqttDeliveryToken;
import org.eclipse.paho.client.mqttv3.MqttCallback;
import org.eclipse.paho.client.mqttv3.MqttMessage;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.context.annotation.Lazy;
import org.springframework.stereotype.Component;

/**
 * MQTT回调处理类
 * 
 * @author ruoyi
 */
@Component
public class MyMQTTCallback implements MqttCallback {

    private static final Logger logger = LoggerFactory.getLogger(MyMQTTCallback.class);

    @Resource
    private DeviceMqttService deviceMqttService;

    @Resource
    private ImagEditServiceDomain imagEditServiceDomain;

    @Resource
    @Lazy
    private MqttConfiguration mqttConfiguration;

    /**
     * 连接丢失回调
     */
    @Override
    public void connectionLost(Throwable cause) {
        logger.error("MQTT连接丢失: {}", cause.getMessage(), cause);
        // 这里可以添加重连逻辑
        mqttConfiguration.subscribeTopics();
    }

    /**
     * 消息到达回调
     */
    @Override
    public void messageArrived(String topic, MqttMessage message) throws Exception {
        try {
            String payload = new String(message.getPayload());
            if (!ImageBase64Util.isValidImageBase64(payload))
                logger.info("收到MQTT消息 - 主题: {}, 消息: {}, QoS: {}", topic, payload, message.getQos());
            if (ImageBase64Util.isValidImageBase64(payload)) {
                logger.info("MQTT接收到图片base64数据");
                imagEditServiceDomain.fromMqttToMinioUploadImageByBase64(topic, payload);
                return;
            }
            if (topic.startsWith("/device")) {
                deviceMqttService.addDeviceRunTimeData(topic, payload);
                return;
            }
            // 根据不同的主题处理不同的业务逻辑
            handleMessage(topic, payload);
        } catch (Exception e) {
            logger.error("处理MQTT消息时发生错误 - 主题: {}, 错误: {}", topic, e.getMessage(), e);
            // 不重新抛出异常，避免影响MQTT连接
        }
    }

    /**
     * 消息发布完成回调
     */
    @Override
    public void deliveryComplete(IMqttDeliveryToken token) {
        logger.info("消息发布完成: {}", token.isComplete());
    }

    /**
     * 处理接收到的消息
     * 
     * @param topic   主题
     * @param payload 消息内容
     */
    private void handleMessage(String topic, String payload) {
        try {
            if (topic.startsWith("A/pick/warn/")) {
                // 处理告警消息
                handleWarningMessage(topic, payload);
            } else if ("A/cmd/resp".equals(topic)) {
                // 处理命令响应消息
                handleCommandResponse(topic, payload);
            } else if ("ABCF".equals(topic)) {
                // 处理ABCF主题消息
                handleABCFMessage(topic, payload);
            } else if ("ABCH".equals(topic)) {
                // 处理ABCH主题消息
                handleABCHMessage(topic, payload);
            } else {
                logger.info("未知主题消息: {} - {}", topic, payload);
            }
        } catch (Exception e) {
            logger.error("处理MQTT消息时发生错误: {}", e.getMessage(), e);
        }
    }

    /**
     * 处理告警消息
     */
    private void handleWarningMessage(String topic, String payload) {
        logger.info("处理告警消息 - 主题: {}, 内容: {}", topic, payload);
        // 在这里添加告警消息的具体处理逻辑
    }

    /**
     * 处理命令响应消息
     */
    private void handleCommandResponse(String topic, String payload) {
        logger.info("处理命令响应消息 - 主题: {}, 内容: {}", topic, payload);
        // 在这里添加命令响应的具体处理逻辑
    }

    /**
     * 处理ABCF主题消息
     */
    private void handleABCFMessage(String topic, String payload) {
        logger.info("处理ABCF消息 - 主题: {}, 内容: {}", topic, payload);
        // 在这里添加ABCF消息的具体处理逻辑
    }

    /**
     * 处理ABCH主题消息
     */
    private void handleABCHMessage(String topic, String payload) {
        logger.info("处理ABCH消息 - 主题: {}, 内容: {}", topic, payload);
        // 在这里添加ABCH消息的具体处理逻辑
    }
}