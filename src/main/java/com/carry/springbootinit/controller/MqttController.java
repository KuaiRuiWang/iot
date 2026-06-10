package com.carry.springbootinit.controller;


import com.carry.springbootinit.common.BaseResponse;
import com.carry.springbootinit.common.ErrorCode;
import com.carry.springbootinit.common.ResultUtils;
import com.carry.springbootinit.exception.BusinessException;
import com.carry.springbootinit.mqtt.client.MyMQTTClient;
import io.swagger.v3.oas.annotations.tags.Tag;
import io.swagger.v3.oas.annotations.Operation;
import org.eclipse.paho.client.mqttv3.MqttException;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.HashMap;
import java.util.Map;

/**
 * MQTT控制器
 * 
 * @author ruoyi
 */
@RestController
@RequestMapping("/mqtt")
@Tag(name = "MQTT控制器")
public class MqttController {

    private static final Logger logger = LoggerFactory.getLogger(MqttController.class);

    @Autowired
    private MyMQTTClient myMQTTClient;

    /**
     * 发布MQTT消息
     *
     * @param topic   主题
     * @param message 消息内容
     * @return 结果
     */
    @PostMapping("/publish")
    @Operation(summary = "发布MQTT消息", description = "向指定主题发布MQTT消息")
    public BaseResponse<String> publish(@RequestParam String topic, @RequestParam String message) {
        try {
            myMQTTClient.publish(topic, message);
            logger.info("发布MQTT消息成功 - 主题: {}, 消息: {}", topic, message);
            return ResultUtils.success("消息发布成功");
        } catch (MqttException e) {
            logger.error("发布MQTT消息失败: {}", e.getMessage(), e);
            throw new BusinessException(ErrorCode.OPERATION_ERROR, "发布MQTT消息失败");
        }
    }

    /**
     * 发布MQTT消息（带QoS和保留标志）
     * 
     * @param topic 主题
     * @param message 消息内容
     * @param qos 服务质量等级（0, 1, 2）
     * @param retained 是否保留消息
     * @return 结果
     */
    @PostMapping("/publish/advanced")
    @Operation(summary = "高级发布MQTT消息", description = "向指定主题发布MQTT消息，支持QoS和保留标志设置")
    public BaseResponse<String> publishAdvanced(
            @RequestParam String topic, 
            @RequestParam String message,
            @RequestParam(defaultValue = "1") int qos,
            @RequestParam(defaultValue = "false") boolean retained) {
        try {
            myMQTTClient.publish(topic, message, qos, retained);
            logger.info("发布MQTT消息成功 - 主题: {}, 消息: {}, QoS: {}, 保留: {}", topic, message, qos, retained);
            return ResultUtils.success("消息发布成功");
        } catch (MqttException e) {
            logger.error("发布MQTT消息失败: {}", e.getMessage(), e);
            throw new BusinessException(ErrorCode.OPERATION_ERROR, "消息发布失败: " + e.getMessage());
        }
    }

    /**
     * 订阅MQTT主题
     * 
     * @param topic 主题
     * @return 结果
     */
    @PostMapping("/subscribe")
    @Operation(summary = "订阅MQTT主题", description = "订阅指定的MQTT主题")
    public BaseResponse<String> subscribe(@RequestParam String topic) {
        try {
            myMQTTClient.subscribe(topic);
            logger.info("订阅MQTT主题成功: {}", topic);
            return ResultUtils.success("主题订阅成功");
        } catch (MqttException e) {
            logger.error("订阅MQTT主题失败: {}", e.getMessage(), e);
            throw new BusinessException(ErrorCode.OPERATION_ERROR, "订阅MQTT主题失败: " + e.getMessage());
        }
    }

    /**
     * 订阅MQTT主题（带QoS）
     * 
     * @param topic 主题
     * @param qos 服务质量等级（0, 1, 2）
     * @return 结果
     */
    @PostMapping("/subscribe/advanced")
    @Operation(summary = "高级订阅MQTT主题", description = "订阅指定的MQTT主题，支持QoS设置")
    public BaseResponse<String> subscribeAdvanced(@RequestParam String topic, @RequestParam(defaultValue = "1") int qos) {
        try {
            myMQTTClient.subscribe(topic, qos);
            logger.info("订阅MQTT主题成功 - 主题: {}, QoS: {}", topic, qos);
            return ResultUtils.success("主题订阅成功");
        } catch (MqttException e) {
            logger.error("订阅MQTT主题失败: {}", e.getMessage(), e);
            throw new BusinessException(ErrorCode.OPERATION_ERROR, "订阅MQTT主题失败: " + e.getMessage());
        }
    }

    /**
     * 取消订阅MQTT主题
     * 
     * @param topic 主题
     * @return 结果
     */
    @PostMapping("/unsubscribe")
    @Operation(summary = "取消订阅MQTT主题", description = "取消订阅指定的MQTT主题")
    public BaseResponse<String> unsubscribe(@RequestParam String topic) {
        try {
            myMQTTClient.unsubscribe(topic);
            logger.info("取消订阅MQTT主题成功: {}", topic);
            return ResultUtils.success("取消订阅成功");
        } catch (MqttException e) {
            logger.error("取消订阅MQTT主题失败: {}", e.getMessage(), e);
            throw new BusinessException(ErrorCode.OPERATION_ERROR, "取消订阅失败: " + e.getMessage());
        }
    }

    /**
     * 获取MQTT连接状态
     * 
     * @return 连接状态
     */
    @GetMapping("/status")
    @Operation(summary = "获取MQTT连接状态", description = "获取当前MQTT客户端的连接状态")
    public BaseResponse<String> getStatus() {
        boolean connected = myMQTTClient.isConnected();
        return ResultUtils.success(connected ? "已连接" : "未连接");
    }

    /**
     * 重新连接MQTT服务器
     * 
     * @return 结果
     */
    @PostMapping("/reconnect")
    @Operation(summary = "重新连接MQTT", description = "重新连接MQTT服务器")
    public BaseResponse<String> reconnect() {
        try {
            myMQTTClient.connect();
            logger.info("MQTT重新连接成功");
            return ResultUtils.success("重新连接成功");
        } catch (MqttException e) {
            logger.error("MQTT重新连接失败: {}", e.getMessage(), e);
            throw new BusinessException(ErrorCode.OPERATION_ERROR, "重新连接失败: " + e.getMessage());
        }
    }

    /**
     * 获取当前订阅的主题列表
     * 
     * @return 订阅主题列表
     */
    @GetMapping("/subscriptions")
    @Operation(summary = "获取订阅列表", description = "获取当前已订阅的MQTT主题列表")
    public BaseResponse<Map<String, Object>> getSubscriptions() {
        try {
            Map<String, Integer> subscribedTopics = myMQTTClient.getSubscribedTopics();
            int topicCount = myMQTTClient.getSubscribedTopicCount();
            
            Map<String, Object> result = new HashMap<>();
            result.put("topics", subscribedTopics);
            result.put("count", topicCount);
            result.put("connected", myMQTTClient.isConnected());
            
            logger.info("获取订阅主题列表成功，共{}个主题", topicCount);
            return ResultUtils.success(result);
        } catch (Exception e) {
            logger.error("获取订阅主题列表失败: {}", e.getMessage(), e);
            throw new BusinessException(ErrorCode.OPERATION_ERROR, "获取订阅主题列表失败: " + e.getMessage());
        }
    }
}