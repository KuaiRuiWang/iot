package com.carry.springbootinit.mqtt.service;

import cn.hutool.json.JSONObject;
import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.carry.springbootinit.model.entity.*;
import com.carry.springbootinit.service.*;
import jakarta.annotation.Resource;
import lombok.extern.slf4j.Slf4j;
import org.springframework.scheduling.annotation.Async;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.ArrayList;
import java.util.List;

@Service
@Slf4j
public class DeviceMqttService {


    @Resource
    private IDeviceService deviceService;

    @Resource
    private IProductService productService;

    @Resource
    private IAttributeService attributeService;

    @Resource
    private IOperatorDictService operatorDictService;

    @Resource
    private IRuleService ruleService;

    @Resource
    private IProductAttributeService productAttributeService;

    @Resource
    private IDeviceDataService deviceDataService;

    @Resource
    private IAlarmLogService alarmLogService;

    @Resource
    private IRegionService regionService;



    @Transactional
    @Async
    public void addDeviceRunTimeData(String topic, String payload) {
        JSONObject jsonObject = new JSONObject(payload);
        List<AlarmLog> alarmLogList = new ArrayList<>();
        Device device = deviceService.getOne(new QueryWrapper<Device>().eq("topic", topic));
        Long deviceId = device.getId();
        if (deviceId == null) {
            log.error("设备不存在");
            return;
        }
        if(!device.getStatus().equals(1)){
            log.error("设备{}已禁用",device.getName());
            return;
        }
        Product product = productService.getOne(new QueryWrapper<Product>().eq("id", device.getProductId()));
        List<Long> attributeIdList = productAttributeService.list(
                new QueryWrapper<ProductAttribute>().eq("productId", product.getId()))
                .stream().map(ProductAttribute::getAttributeId).toList();
        List<Attribute> attributeList = attributeService.listByIds(attributeIdList);
        List<DeviceData> deviceDataList = new ArrayList<>();
        for (Attribute attribute : attributeList) {
            DeviceData deviceData = new DeviceData();
            deviceData.setDeviceId(deviceId);
            deviceData.setAttributeId(attribute.getId());
            if (jsonObject.containsKey(attribute.getValueName())){
                String value = jsonObject.get(attribute.getValueName()).toString();
                deviceData.setValue(value);
                deviceDataList.add(deviceData);
                // 检查是否触发报警规则
                saveAlarmLog(deviceData, attribute, value);
            }else {
                log.error("下位机传入属性缺失，" + "，设备名称:" + device.getName()
                        + "\t缺失属性：" + attribute.getName());
                continue;
            }
        }

        deviceDataService.saveBatch(deviceDataList);
    }

    private void saveAlarmLog(DeviceData deviceData, Attribute attribute, String value) {
        // 获取该属性的所有规则
        List<Rule> ruleList = ruleService.list(new QueryWrapper<Rule>().eq("attributeId", attribute.getId()));
        if (ruleList.isEmpty()) {
            return; // 没有规则，不需要检查报警
        }

        // 获取所有操作符字典
        List<Long> operatorIdList = ruleList.stream().map(Rule::getOperatorId).toList();
        List<OperatorDict> operatorDictList = operatorDictService.listByIds(operatorIdList);
        
        // 根据数据类型进行规则判断
        switch (attribute.getDataType()) {
            case "Double": {
                try {
                    Double valueDouble = Double.parseDouble(value);
                    checkDoubleRules(deviceData, attribute, valueDouble, ruleList, operatorDictList);
                } catch (NumberFormatException e) {
                    log.error("数值转换失败，属性：{}，值：{}", attribute.getName(), value);
                }
                break;
            }
            case "Float": {
                try {
                    Float valueFloat = Float.parseFloat(value);
                    checkFloatRules(deviceData, attribute, valueFloat, ruleList, operatorDictList);
                } catch (NumberFormatException e) {
                    log.error("浮点数转换失败，属性：{}，值：{}", attribute.getName(), value);
                }
                break;
            }
            case "Integer": {
                try {
                    Integer valueInteger = Integer.parseInt(value);
                    checkIntegerRules(deviceData, attribute, valueInteger, ruleList, operatorDictList);
                } catch (NumberFormatException e) {
                    log.error("整数转换失败，属性：{}，值：{}", attribute.getName(), value);
                }
                break;
            }
            case "Long": {
                try {
                    Long valueLong = Long.parseLong(value);
                    checkLongRules(deviceData, attribute, valueLong, ruleList, operatorDictList);
                } catch (NumberFormatException e) {
                    log.error("长整数转换失败，属性：{}，值：{}", attribute.getName(), value);
                }
                break;
            }
            case "Boolean": {
                try {
                    Boolean valueBoolean = Boolean.parseBoolean(value);
                    checkBooleanRules(deviceData, attribute, valueBoolean, ruleList, operatorDictList);
                } catch (Exception e) {
                    log.error("布尔值转换失败，属性：{}，值：{}", attribute.getName(), value);
                }
                break;
            }
            case "String": {
                checkStringRules(deviceData, attribute, value, ruleList, operatorDictList);
                break;
            }
            case "Date":
            case "DateTime":
            case "Time":
            case "Timestamp": {
                checkDateTimeRules(deviceData, attribute, value, ruleList, operatorDictList);
                break;
            }
            default:
                log.warn("不支持的数据类型：{}", attribute.getDataType());
        }
    }

    /**
     * 检查Double类型的规则
     */
    private void checkDoubleRules(DeviceData deviceData, Attribute attribute, Double value, 
                                 List<Rule> ruleList, List<OperatorDict> operatorDictList) {
        for (Rule rule : ruleList) {
            OperatorDict operatorDict = operatorDictList.stream()
                    .filter(op -> op.getId().equals(rule.getOperatorId()))
                    .findFirst()
                    .orElse(null);
            
            if (operatorDict == null) {
                continue;
            }
            
            boolean isAlarm = false;
            String operatorCode = operatorDict.getCode();
            Double thresholdValue = rule.getThresholdValue();
            
            switch (operatorCode.toUpperCase()) {
                case "GT": // 大于
                    isAlarm = value > thresholdValue;
                    break;
                case "GTE": // 大于等于
                    isAlarm = value >= thresholdValue;
                    break;
                case "LT": // 小于
                    isAlarm = value < thresholdValue;
                    break;
                case "LTE": // 小于等于
                    isAlarm = value <= thresholdValue;
                    break;
                case "EQ": // 等于
                    isAlarm = value.equals(thresholdValue);
                    break;
                case "NEQ": // 不等于
                    isAlarm = !value.equals(thresholdValue);
                    break;
                default:
                    log.warn("不支持的操作符：{}", operatorCode);
                    continue;
            }
            
            if (isAlarm) {
                createAlarmLog(deviceData, attribute, rule, operatorDict, value.toString(), value);
            }
        }
    }

    /**
     * 检查Float类型的规则
     */
    private void checkFloatRules(DeviceData deviceData, Attribute attribute, Float value, 
                                List<Rule> ruleList, List<OperatorDict> operatorDictList) {
        for (Rule rule : ruleList) {
            OperatorDict operatorDict = operatorDictList.stream()
                    .filter(op -> op.getId().equals(rule.getOperatorId()))
                    .findFirst()
                    .orElse(null);
            
            if (operatorDict == null) {
                continue;
            }
            
            boolean isAlarm = false;
            String operatorCode = operatorDict.getCode();
            Double thresholdValue = rule.getThresholdValue();
            
            switch (operatorCode.toUpperCase()) {
                case "GT": // 大于
                    isAlarm = value > thresholdValue;
                    break;
                case "GTE": // 大于等于
                    isAlarm = value >= thresholdValue;
                    break;
                case "LT": // 小于
                    isAlarm = value < thresholdValue;
                    break;
                case "LTE": // 小于等于
                    isAlarm = value <= thresholdValue;
                    break;
                case "EQ": // 等于
                    isAlarm = value.doubleValue() == thresholdValue;
                    break;
                case "NEQ": // 不等于
                    isAlarm = value.doubleValue() != thresholdValue;
                    break;
                default:
                    log.warn("不支持的操作符：{}", operatorCode);
                    continue;
            }
            
            if (isAlarm) {
                createAlarmLog(deviceData, attribute, rule, operatorDict, value.toString(), value.doubleValue());
            }
        }
    }

    /**
     * 检查Integer类型的规则
     */
    private void checkIntegerRules(DeviceData deviceData, Attribute attribute, Integer value, 
                                  List<Rule> ruleList, List<OperatorDict> operatorDictList) {
        for (Rule rule : ruleList) {
            OperatorDict operatorDict = operatorDictList.stream()
                    .filter(op -> op.getId().equals(rule.getOperatorId()))
                    .findFirst()
                    .orElse(null);
            
            if (operatorDict == null) {
                continue;
            }
            
            boolean isAlarm = false;
            String operatorCode = operatorDict.getCode();
            Double thresholdValue = rule.getThresholdValue();
            
            switch (operatorCode.toUpperCase()) {
                case "GT": // 大于
                    isAlarm = value > thresholdValue;
                    break;
                case "GTE": // 大于等于
                    isAlarm = value >= thresholdValue;
                    break;
                case "LT": // 小于
                    isAlarm = value < thresholdValue;
                    break;
                case "LTE": // 小于等于
                    isAlarm = value <= thresholdValue;
                    break;
                case "EQ": // 等于
                    isAlarm = value.doubleValue() == thresholdValue;
                    break;
                case "NEQ": // 不等于
                    isAlarm = value.doubleValue() != thresholdValue;
                    break;
                default:
                    log.warn("不支持的操作符：{}", operatorCode);
                    continue;
            }
            
            if (isAlarm) {
                createAlarmLog(deviceData, attribute, rule, operatorDict, value.toString(), value.doubleValue());
            }
        }
    }

    /**
     * 检查Long类型的规则
     */
    private void checkLongRules(DeviceData deviceData, Attribute attribute, Long value, 
                               List<Rule> ruleList, List<OperatorDict> operatorDictList) {
        for (Rule rule : ruleList) {
            OperatorDict operatorDict = operatorDictList.stream()
                    .filter(op -> op.getId().equals(rule.getOperatorId()))
                    .findFirst()
                    .orElse(null);
            
            if (operatorDict == null) {
                continue;
            }
            
            boolean isAlarm = false;
            String operatorCode = operatorDict.getCode();
            Double thresholdValue = rule.getThresholdValue();
            
            switch (operatorCode.toUpperCase()) {
                case "GT": // 大于
                    isAlarm = value > thresholdValue;
                    break;
                case "GTE": // 大于等于
                    isAlarm = value >= thresholdValue;
                    break;
                case "LT": // 小于
                    isAlarm = value < thresholdValue;
                    break;
                case "LTE": // 小于等于
                    isAlarm = value <= thresholdValue;
                    break;
                case "EQ": // 等于
                    isAlarm = value.doubleValue() == thresholdValue;
                    break;
                case "NEQ": // 不等于
                    isAlarm = value.doubleValue() != thresholdValue;
                    break;
                default:
                    log.warn("不支持的操作符：{}", operatorCode);
                    continue;
            }
            
            if (isAlarm) {
                createAlarmLog(deviceData, attribute, rule, operatorDict, value.toString(), value.doubleValue());
            }
        }
    }

    /**
     * 检查Boolean类型的规则
     */
    private void checkBooleanRules(DeviceData deviceData, Attribute attribute, Boolean value, 
                                  List<Rule> ruleList, List<OperatorDict> operatorDictList) {
        for (Rule rule : ruleList) {
            OperatorDict operatorDict = operatorDictList.stream()
                    .filter(op -> op.getId().equals(rule.getOperatorId()))
                    .findFirst()
                    .orElse(null);
            
            if (operatorDict == null) {
                continue;
            }
            
            boolean isAlarm = false;
            String operatorCode = operatorDict.getCode();
            
            switch (operatorCode.toUpperCase()) {
                case "EQ": // 等于
                    // 对于布尔值，阈值为1表示true，0表示false
                    boolean expectedValue = rule.getThresholdValue() != null && rule.getThresholdValue() == 1.0;
                    isAlarm = value.equals(expectedValue);
                    break;
                case "NEQ": // 不等于
                    boolean expectedValue2 = rule.getThresholdValue() != null && rule.getThresholdValue() == 1.0;
                    isAlarm = !value.equals(expectedValue2);
                    break;
                default:
                    log.warn("布尔类型不支持的操作符：{}", operatorCode);
                    continue;
            }
            
            if (isAlarm) {
                createAlarmLog(deviceData, attribute, rule, operatorDict, value.toString(), value ? 1.0 : 0.0);
            }
        }
    }

    /**
     * 检查日期时间类型的规则
     */
    private void checkDateTimeRules(DeviceData deviceData, Attribute attribute, String value, 
                                   List<Rule> ruleList, List<OperatorDict> operatorDictList) {
        for (Rule rule : ruleList) {
            OperatorDict operatorDict = operatorDictList.stream()
                    .filter(op -> op.getId().equals(rule.getOperatorId()))
                    .findFirst()
                    .orElse(null);
            
            if (operatorDict == null) {
                continue;
            }
            
            boolean isAlarm = false;
            String operatorCode = operatorDict.getCode();
            String thresholdStr = rule.getThresholdValue() != null ? rule.getThresholdValue().toString() : "";
            
            try {
                // 尝试将字符串转换为时间戳进行比较
                long valueTimestamp = parseDateTime(value);
                long thresholdTimestamp = parseDateTime(thresholdStr);
                
                switch (operatorCode.toUpperCase()) {
                    case "GT": // 大于（晚于）
                        isAlarm = valueTimestamp > thresholdTimestamp;
                        break;
                    case "GTE": // 大于等于
                        isAlarm = valueTimestamp >= thresholdTimestamp;
                        break;
                    case "LT": // 小于（早于）
                        isAlarm = valueTimestamp < thresholdTimestamp;
                        break;
                    case "LTE": // 小于等于
                        isAlarm = valueTimestamp <= thresholdTimestamp;
                        break;
                    case "EQ": // 等于
                        isAlarm = valueTimestamp == thresholdTimestamp;
                        break;
                    case "NEQ": // 不等于
                        isAlarm = valueTimestamp != thresholdTimestamp;
                        break;
                    default:
                        log.warn("日期时间类型不支持的操作符：{}", operatorCode);
                        continue;
                }
                
                if (isAlarm) {
                    createAlarmLog(deviceData, attribute, rule, operatorDict, value, (double) valueTimestamp);
                }
            } catch (Exception e) {
                log.error("日期时间解析失败，属性：{}，值：{}", attribute.getName(), value);
            }
        }
    }

    /**
     * 解析日期时间字符串为时间戳
     */
    private long parseDateTime(String dateTimeStr) {
        try {
            // 尝试解析ISO格式的日期时间
            return java.time.LocalDateTime.parse(dateTimeStr).atZone(java.time.ZoneId.systemDefault()).toInstant().toEpochMilli();
        } catch (Exception e1) {
            try {
                // 尝试解析时间戳
                return Long.parseLong(dateTimeStr);
            } catch (Exception e2) {
                try {
                    // 尝试解析日期格式 yyyy-MM-dd
                    return java.time.LocalDate.parse(dateTimeStr).atStartOfDay().atZone(java.time.ZoneId.systemDefault()).toInstant().toEpochMilli();
                } catch (Exception e3) {
                    throw new RuntimeException("无法解析日期时间：" + dateTimeStr);
                }
            }
        }
    }

    /**
     * 检查String类型的规则
     */
    private void checkStringRules(DeviceData deviceData, Attribute attribute, String value, 
                                 List<Rule> ruleList, List<OperatorDict> operatorDictList) {
        for (Rule rule : ruleList) {
            OperatorDict operatorDict = operatorDictList.stream()
                    .filter(op -> op.getId().equals(rule.getOperatorId()))
                    .findFirst()
                    .orElse(null);
            
            if (operatorDict == null) {
                continue;
            }
            
            boolean isAlarm = false;
            String operatorCode = operatorDict.getCode();
            String thresholdStr = rule.getThresholdValue() != null ? rule.getThresholdValue().toString() : "";
            
            switch (operatorCode.toUpperCase()) {
                case "EQ": // 等于
                    isAlarm = value.equals(thresholdStr);
                    break;
                case "NEQ": // 不等于
                    isAlarm = !value.equals(thresholdStr);
                    break;
                case "LIKE": // 包含
                    isAlarm = value.contains(thresholdStr);
                    break;
                case "NOT_LIKE": // 不包含
                    isAlarm = !value.contains(thresholdStr);
                    break;
                case "IS_NULL": // 为空
                    isAlarm = value == null || value.trim().isEmpty();
                    break;
                case "IS_NOT_NULL": // 不为空
                    isAlarm = value != null && !value.trim().isEmpty();
                    break;
                default:
                    log.warn("字符串类型不支持的操作符：{}", operatorCode);
                    continue;
            }
            
            if (isAlarm) {
                createAlarmLog(deviceData, attribute, rule, operatorDict, value, null);
            }
        }
    }

    /**
     * 创建报警日志
     */
    private void createAlarmLog(DeviceData deviceData, Attribute attribute, Rule rule, 
                               OperatorDict operatorDict, String actualValue, Double numericValue) {
        AlarmLog alarmLog = new AlarmLog();
        alarmLog.setDeviceId(deviceData.getDeviceId());
        Device device = deviceService.getById(deviceData.getDeviceId());
        Region region = regionService.getById(device.getRegionId());
        alarmLog.setAttributeId(attribute.getId());
        alarmLog.setAttributeName(attribute.getName());
        alarmLog.setRuleId(rule.getId());
        alarmLog.setRuleDescription(rule.getDescription());
        alarmLog.setValue(numericValue);
        alarmLog.setThresholdValue(rule.getThresholdValue());
        alarmLog.setOperator(operatorDict.getCode());
        alarmLog.setTriggeredTime(java.time.LocalDateTime.now());
        alarmLog.setCreatedTime(java.time.LocalDateTime.now());
        alarmLog.setUpdatedTime(java.time.LocalDateTime.now());
        
        // 生成报警消息
        String warnMessage = generateWarnMessage(device,region,attribute, rule, operatorDict, actualValue);
        alarmLog.setWarnMessage(warnMessage);
        
        // 保存报警日志
        alarmLogService.save(alarmLog);
        
        log.warn("触发报警：{}", warnMessage);
    }

    /**
     * 生成报警消息
     */
    private String generateWarnMessage(Device device,Region region,Attribute attribute, Rule rule, OperatorDict operatorDict, String actualValue) {
        String address = "";
        if (region.getStreet()!= null) {
            address = region.getProvince() + region.getCity() + region.getArea()+ region.getStreet()+""+region.getName();
        }else {
            address = region.getProvince() + region.getCity() + region.getArea()+""+region.getName();
        }
        return String.format("区域[%s]-设备[%s]-属性[%s]触发报警规则：%s，阈值：%s，实际值：%s，操作符：%s",
                address,
                device.getName(),
                attribute.getName(), 
                rule.getDescription(), 
                rule.getThresholdValue(), 
                actualValue, 
                operatorDict.getName());
    }

}
