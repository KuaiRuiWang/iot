package com.carry.springbootinit.mqtt.client;


import com.carry.springbootinit.mqtt.callback.MyMQTTCallback;
import jakarta.annotation.PreDestroy;
import org.eclipse.paho.client.mqttv3.MqttClient;
import org.eclipse.paho.client.mqttv3.MqttConnectOptions;
import org.eclipse.paho.client.mqttv3.MqttException;
import org.eclipse.paho.client.mqttv3.MqttMessage;
import org.eclipse.paho.client.mqttv3.persist.MemoryPersistence;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.Executors;
import java.util.concurrent.ScheduledExecutorService;
import java.util.concurrent.TimeUnit;

/**
 * 自定义MQTT客户端
 * 
 * @author ruoyi
 */
@Component
public class MyMQTTClient {



    private static final Logger logger = LoggerFactory.getLogger(MyMQTTClient.class);

    private MqttClient client;
    private String host;
    private String username;
    private String password;
    private String clientId;
    private int timeout;
    private int keepAlive;
    private boolean isConnected = false;

    @Autowired
    private MyMQTTCallback mqttCallback;

    private ScheduledExecutorService scheduler = Executors.newSingleThreadScheduledExecutor();
    
    // 维护订阅主题的集合，key为主题，value为QoS等级
    private final Map<String, Integer> subscribedTopics = new ConcurrentHashMap<>();

    /**
     * 构造函数
     */
    public MyMQTTClient() {
    }

    /**
     * 初始化MQTT客户端
     */
    public void init(String host, String username, String password, String clientId, int timeout, int keepAlive) {
        this.host = host;
        this.username = username;
        this.password = password;
        this.clientId = clientId;
        this.timeout = timeout;
        this.keepAlive = keepAlive;
    }

    /**
     * 连接MQTT服务器
     */
    public void connect() throws MqttException {
        try {
            if (client != null && client.isConnected()) {
                logger.info("MQTT客户端已连接");
                return;
            }

            client = new MqttClient(host, clientId, new MemoryPersistence());
            
            MqttConnectOptions options = new MqttConnectOptions();
            options.setUserName(username);
            options.setPassword(password.toCharArray());
            options.setConnectionTimeout(timeout);
            options.setKeepAliveInterval(keepAlive);
            options.setCleanSession(true);
            options.setAutomaticReconnect(true);

            // 设置回调
            client.setCallback(mqttCallback);

            logger.info("正在连接MQTT服务器: {}", host);
            client.connect(options);
            isConnected = true;
            logger.info("MQTT客户端连接成功");

            // 启动心跳检测
            startHeartbeat();

        } catch (MqttException e) {
            logger.error("MQTT客户端连接失败: {}", e.getMessage(), e);
            isConnected = false;
            throw e;
        }
    }

    /**
     * 断开连接
     */
    public void disconnect() {
        try {
            if (client != null && client.isConnected()) {
                client.disconnect();
                logger.info("MQTT客户端断开连接");
            }
            isConnected = false;
        } catch (MqttException e) {
            logger.error("MQTT客户端断开连接失败: {}", e.getMessage(), e);
        }
    }

    /**
     * 发布消息
     */
    public void publish(String topic, String message) throws MqttException {
        publish(topic, message, 1, false);
    }

    /**
     * 发布消息
     * 
     * @param topic 主题
     * @param message 消息内容
     * @param qos 服务质量等级
     * @param retained 是否保留消息
     */
    public void publish(String topic, String message, int qos, boolean retained) throws MqttException {
        if (!isConnected()) {
            logger.warn("MQTT客户端未连接，尝试重新连接");
            connect();
        }

        try {
            MqttMessage mqttMessage = new MqttMessage(message.getBytes());
            mqttMessage.setQos(qos);
            mqttMessage.setRetained(retained);
            
            client.publish(topic, mqttMessage);
            logger.info("发布MQTT消息成功 - 主题: {}, 消息: {}", topic, message);
        } catch (MqttException e) {
            logger.error("发布MQTT消息失败 - 主题: {}, 消息: {}, 错误: {}", topic, message, e.getMessage(), e);
            throw e;
        }
    }

    /**
     * 订阅主题
     */
    public void subscribe(String topic) throws MqttException {
        subscribe(topic, 1);
    }

    /**
     * 订阅主题
     * 
     * @param topic 主题
     * @param qos 服务质量等级
     */
    public void subscribe(String topic, int qos) throws MqttException {
        if (!isConnected()) {
            logger.warn("MQTT客户端未连接，尝试重新连接");
            connect();
        }

        try {
            client.subscribe(topic, qos);
            subscribedTopics.put(topic, qos);
            logger.info("订阅MQTT主题成功: {}", topic);
        } catch (MqttException e) {
            logger.error("订阅MQTT主题失败 - 主题: {}, 错误: {}", topic, e.getMessage(), e);
            throw e;
        }
    }

    /**
     * 取消订阅
     */
    public void unsubscribe(String topic) throws MqttException {
        if (!isConnected()) {
            logger.warn("MQTT客户端未连接");
            return;
        }

        try {
            client.unsubscribe(topic);
            subscribedTopics.remove(topic);
            logger.info("取消订阅MQTT主题成功: {}", topic);
        } catch (MqttException e) {
            logger.error("取消订阅MQTT主题失败 - 主题: {}, 错误: {}", topic, e.getMessage(), e);
            throw e;
        }
    }

    /**
     * 检查连接状态
     */
    public boolean isConnected() {
        return client != null && client.isConnected() && isConnected;
    }

    /**
     * 获取当前订阅的主题列表
     * 
     * @return 订阅主题的集合，key为主题，value为QoS等级
     */
    public Map<String, Integer> getSubscribedTopics() {
        return new ConcurrentHashMap<>(subscribedTopics);
    }

    /**
     * 获取订阅主题的数量
     * 
     * @return 订阅主题数量
     */
    public int getSubscribedTopicCount() {
        return subscribedTopics.size();
    }

    /**
     * 启动心跳检测
     */
    private void startHeartbeat() {
        scheduler.scheduleWithFixedDelay(() -> {
            try {
                if (!isConnected()) {
                    logger.warn("MQTT连接丢失，尝试重新连接");
                    connect();
                }
            } catch (Exception e) {
                logger.error("MQTT心跳检测失败: {}", e.getMessage(), e);
            }
        }, 30, 30, TimeUnit.SECONDS);
    }

    /**
     * 销毁资源
     */
    @PreDestroy
    public void destroy() {
        try {
            if (scheduler != null && !scheduler.isShutdown()) {
                scheduler.shutdown();
            }
            disconnect();
            if (client != null) {
                client.close();
            }
        } catch (Exception e) {
            logger.error("销毁MQTT客户端资源失败: {}", e.getMessage(), e);
        }
    }
}