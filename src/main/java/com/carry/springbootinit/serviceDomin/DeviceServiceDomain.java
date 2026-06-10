package com.carry.springbootinit.serviceDomin;

import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.core.conditions.update.UpdateWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.carry.springbootinit.common.ErrorCode;
import com.carry.springbootinit.exception.BusinessException;
import com.carry.springbootinit.model.dto.device.DeviceAddRequest;
import com.carry.springbootinit.model.dto.device.DeviceRunTimeDateHistoryQueryRequest;
import com.carry.springbootinit.model.dto.device.DeviceUpdateRequest;
import com.carry.springbootinit.model.entity.*;
import com.carry.springbootinit.service.*;
import com.carry.springbootinit.model.vo.device.DeviceListVO;
import com.carry.springbootinit.model.vo.device.DeviceRunTimeDateHistoryVO;
import com.carry.springbootinit.model.vo.device.DeviceRunTimeDateVO;
import com.carry.springbootinit.mqtt.client.MyMQTTClient;
import jakarta.annotation.Resource;
import lombok.extern.slf4j.Slf4j;
import org.eclipse.paho.client.mqttv3.MqttException;
import org.springframework.beans.BeanUtils;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

@Slf4j
@Service
public class DeviceServiceDomain {
    @Resource
    private IDeviceService deviceService;

    @Resource
    private IDeviceDataService deviceDataService;

    @Resource
    private IProductAttributeService productAttributeService;

    @Resource
    private IProductService productService;

    @Resource
    private IRegionService regionService;

    @Resource
    private IRegionDeviceService regionDeviceService;

    @Resource
    private IAttributeService attributeService;

    @Resource
    private MyMQTTClient myMQTTClient;

    private static final String baseTopic = "/device/";

    @Transactional
    public Boolean add(DeviceAddRequest deviceAddRequest) throws MqttException {
        Long productId = deviceAddRequest.getProductId();
        Product product = productService.getById(productId);
        if (product == null)
            throw new BusinessException(ErrorCode.NOT_FOUND_ERROR, "产品不存在");
        Region region = regionService.getById(deviceAddRequest.getRegionId());
        if (region == null)
            throw new BusinessException(ErrorCode.NOT_FOUND_ERROR, "区域不存在");
        String uuid = UUID.randomUUID().toString();
        String topic = baseTopic + uuid;
        Device device = new Device();
        device.setName(deviceAddRequest.getName());
        device.setProductId(productId);
        device.setTopic(topic);
        device.setRegionId(region.getId());
        device.setDescription(deviceAddRequest.getDescription());
        device.setStatus(0);
        if (deviceService.save(device)) {
            regionDeviceService.save(new RegionDevice().setRegionId(region.getId()).setDeviceId(device.getId()));
            if (myMQTTClient.isConnected())
                myMQTTClient.subscribe(topic);
            return true;
        }
        return false;
    }

    public List<DeviceListVO> list() {
        List<DeviceListVO> deviceListVOS = new ArrayList<>();
        List<Device> deviceList = deviceService.list();
        if (deviceList.isEmpty())
            throw new BusinessException(ErrorCode.NOT_FOUND_ERROR, "暂无设备");
        List<Region> regionList = regionService.listByIds(
                deviceList.stream().map(Device::getRegionId).toList());
        List<Product> productList = productService.listByIds(
                deviceList.stream().map(Device::getProductId).toList());
        List<ProductAttribute> productAttributes = productAttributeService.list(
                new QueryWrapper<ProductAttribute>()
                        .in("productId", productList.stream().map(Product::getId).toList()));
        List<Attribute> attributes = attributeService.listByIds(
                productAttributes.stream().map(ProductAttribute::getAttributeId).toList());
        for (Device device : deviceList) {
            DeviceListVO deviceListVO = new DeviceListVO();
            deviceListVO.setId(device.getId());
            deviceListVO.setName(device.getName());
            deviceListVO.setRegionId(device.getRegionId());
            regionList.forEach(region -> {
                if (region.getId().equals(device.getRegionId()))
                    deviceListVO.setRegionName(getRegionNameToVO(region));
            });
            deviceListVO.setProductId(device.getProductId());
            productList.forEach(product -> {
                if (product.getId().equals(device.getProductId()))
                    deviceListVO.setProductName(product.getName());
            });
            attributes.forEach(attribute -> {
                List<Attribute> attributeList = new ArrayList<>();
                if (productAttributes.stream().anyMatch(
                        productAttribute -> productAttribute.getAttributeId().equals(attribute.getId()))) {
                    attributeList.add(attribute);
                }
                deviceListVO.setAttributes(attributeList);
            });
            deviceListVO.setTopic(device.getTopic());
            deviceListVO.setStatus(device.getStatus());
            deviceListVO.setCreateTime(device.getCreatedTime());
            deviceListVO.setDescription(device.getDescription());
            deviceListVOS.add(deviceListVO);
        }
        return deviceListVOS;
    }

    private String getRegionNameToVO(Region region) {
        return region.getProvince() + "-"
                + region.getCity()
                + "-" + region.getArea()
                + "-" + region.getStreet()
                + "-" + region.getName();
    }

    @Transactional
    public Boolean delete(Long id) {
        Device device = deviceService.getById(id);
        if (device == null)
            throw new BusinessException(ErrorCode.NOT_FOUND_ERROR, "设备不存在");
        deviceDataService.remove(new QueryWrapper<DeviceData>().eq("deviceId", id));
        return deviceService.removeById(id);
    }

    public Boolean update(DeviceUpdateRequest deviceUpdateRequest) {
        Device device = new Device();
        BeanUtils.copyProperties(deviceUpdateRequest, device);
        return deviceService.updateById(device);
    }

    @Transactional(readOnly = true)
    public List<DeviceRunTimeDateVO> getRuntimeDate(Long id) {
        Device device = deviceService.getById(id);
        if (device == null)
            throw new BusinessException(ErrorCode.NOT_FOUND_ERROR, "设备不存在");
        List<ProductAttribute> attributeList = productAttributeService.list(
                new QueryWrapper<ProductAttribute>().eq("productId", device.getProductId()));
        List<Long> attributeIds = new ArrayList<>();
        attributeList.forEach(
                productAttribute -> attributeIds.add(productAttribute.getAttributeId()));
        List<Attribute> attributes = attributeService.listByIds(attributeIds);
        // 构建查询条件：查询该设备id的最新的一条数据（按 timestamp 降序，取第一条）
        List<DeviceData> latestDataList = new ArrayList<>();
        attributeIds.forEach(attributeId -> {
            DeviceData latestData = deviceDataService.getOne(
                    new QueryWrapper<DeviceData>()
                            .eq("deviceId", id)// 设备ID匹配
                            .eq("attributeId", attributeId)
                            // 按时间倒序
                            .orderByDesc("timestamp")
                            // 只取第一条（某些数据库如MySQL支持LIMIT，也可以用first()方式）
                            .last("LIMIT 1"));
            if (latestData == null) {
                DeviceData deviceData = new DeviceData();
                deviceData.setDeviceId(id);
                deviceData.setAttributeId(attributeId);
                deviceData.setTimestamp(LocalDateTime.now());
                deviceData.setValue("无");
                latestDataList.add(deviceData);
                //log.error("设备{}的属性{}没有数据", id, attributeId);
                // 结束本次循环
                return;
            }
            ;
            latestDataList.add(latestData);
        });
        List<DeviceRunTimeDateVO> deviceRunTimeDateVOAttributeList = new ArrayList<>();
        attributes.forEach(attribute -> {
            DeviceRunTimeDateVO deviceRunTimeDateVOAttribute = new DeviceRunTimeDateVO();
            deviceRunTimeDateVOAttribute.setAttributeId(attribute.getId());
            deviceRunTimeDateVOAttribute.setName(attribute.getName());
            deviceRunTimeDateVOAttribute.setValueName(attribute.getValueName());
            deviceRunTimeDateVOAttribute.setUnit(attribute.getUnit());
            latestDataList.forEach(latestData -> {
                if (latestData.getAttributeId().equals(attribute.getId()))
                    deviceRunTimeDateVOAttribute.setValue(latestData.getValue());
            });
            deviceRunTimeDateVOAttributeList.add(deviceRunTimeDateVOAttribute);
        });
        return deviceRunTimeDateVOAttributeList;
    }

    public List<DeviceRunTimeDateHistoryVO> getRuntimeDateHistory(Long id) {
        Device device = deviceService.getById(id);
        if (device == null)
            throw new BusinessException(ErrorCode.NOT_FOUND_ERROR, "设备不存在");
        List<ProductAttribute> attributeList = productAttributeService.list(
                new QueryWrapper<ProductAttribute>().eq("productId", device.getProductId()));
        List<Long> attributeIdList = attributeList.stream().map(ProductAttribute::getAttributeId).toList();
        List<DeviceRunTimeDateHistoryVO> deviceRunTimeDateHistoryVOList = new ArrayList<>();
        List<Attribute> attributes = attributeService.listByIds(attributeIdList);
        attributes.forEach(attribute -> {
            DeviceRunTimeDateHistoryVO deviceRunTimeDateHistoryVO = new DeviceRunTimeDateHistoryVO();
            deviceRunTimeDateHistoryVO.setName(attribute.getName());
            deviceRunTimeDateHistoryVO.setValueName(attribute.getValueName());
            deviceRunTimeDateHistoryVO.setUnit(attribute.getUnit());
            List<DeviceData> deviceDataList = deviceDataService.list(
                    new QueryWrapper<DeviceData>()
                            .eq("deviceId", id)
                            .eq("attributeId", attribute.getId())
                            .orderByDesc("timestamp"));
            // 5. 转为 List<ValueRecord>
            List<DeviceRunTimeDateHistoryVO.ValueRecord> records = deviceDataList.stream()
                    .map(data -> new DeviceRunTimeDateHistoryVO.ValueRecord(
                            data.getValue(),
                            data.getTimestamp()))
                    .toList();
            deviceRunTimeDateHistoryVO.setRunTimeDate(records);
            deviceRunTimeDateHistoryVOList.add(deviceRunTimeDateHistoryVO);
        });
        return deviceRunTimeDateHistoryVOList;
    }

    public Boolean onlineOrOffline(Long id) {
        Device device = deviceService.getById(id);
        if (device == null)
            throw new BusinessException(ErrorCode.NOT_FOUND_ERROR, "设备不存在");
        if (device.getStatus() == 1)
            return deviceService.update(new UpdateWrapper<Device>().set("status", 0).eq("id", id));
        else
            return deviceService.update(new UpdateWrapper<Device>().set("status", 1).eq("id", id));
    }

    public Page<DeviceRunTimeDateHistoryVO> getRuntimeDateHistoryByPage(
            DeviceRunTimeDateHistoryQueryRequest deviceRunTimeDateHistoryQueryRequest) {
        QueryWrapper<DeviceData> queryWrapper = new QueryWrapper<DeviceData>()
                .eq("deviceId", deviceRunTimeDateHistoryQueryRequest.getDeviceId())
                .eq("attributeId", deviceRunTimeDateHistoryQueryRequest.getAttributeId());
        if (deviceRunTimeDateHistoryQueryRequest.getStartTime() != null)
            queryWrapper.ge("timestamp", deviceRunTimeDateHistoryQueryRequest.getStartTime());
        if (deviceRunTimeDateHistoryQueryRequest.getEndTime() != null)
            queryWrapper.le("timestamp", deviceRunTimeDateHistoryQueryRequest.getEndTime());
        queryWrapper.orderByDesc("timestamp");
        Attribute attribute = attributeService.getById(deviceRunTimeDateHistoryQueryRequest.getAttributeId());
        int current = deviceRunTimeDateHistoryQueryRequest.getCurrent() > 0
                ? deviceRunTimeDateHistoryQueryRequest.getCurrent()
                : 1;
        int pageSize = deviceRunTimeDateHistoryQueryRequest.getPageSize() > 0
                ? deviceRunTimeDateHistoryQueryRequest.getPageSize()
                : 10;
        Page<DeviceData> deviceDataPageList = deviceDataService.page(new Page<>(current, pageSize), queryWrapper);
        List<DeviceData> deviceDataList = deviceDataPageList.getRecords();
        DeviceRunTimeDateHistoryVO deviceRunTimeDateHistoryVO = new DeviceRunTimeDateHistoryVO();
        deviceRunTimeDateHistoryVO.setName(attribute.getName());
        deviceRunTimeDateHistoryVO.setValueName(attribute.getValueName());
        deviceRunTimeDateHistoryVO.setUnit(attribute.getUnit());
        List<DeviceRunTimeDateHistoryVO.ValueRecord> records = deviceDataList.stream()
                .map(data -> new DeviceRunTimeDateHistoryVO.ValueRecord(
                        data.getValue(),
                        data.getTimestamp()))
                .toList();
        deviceRunTimeDateHistoryVO.setRunTimeDate(records);
        Page<DeviceRunTimeDateHistoryVO> deviceRunTimeDateHistoryVOPage = new Page<>();
        deviceRunTimeDateHistoryVOPage.setRecords(List.of(deviceRunTimeDateHistoryVO));
        deviceRunTimeDateHistoryVOPage.setTotal(deviceDataPageList.getTotal());
        deviceRunTimeDateHistoryVOPage.setCurrent(deviceDataPageList.getCurrent());
        deviceRunTimeDateHistoryVOPage.setPages(deviceDataPageList.getPages());
        deviceRunTimeDateHistoryVOPage.setSize(deviceDataPageList.getSize());
        return deviceRunTimeDateHistoryVOPage;
    }
}
