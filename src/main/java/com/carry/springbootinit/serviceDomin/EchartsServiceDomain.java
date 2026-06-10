package com.carry.springbootinit.serviceDomin;

import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.carry.springbootinit.common.ErrorCode;
import com.carry.springbootinit.constant.CommonConstant;
import com.carry.springbootinit.constant.DatabaseConsts;
import com.carry.springbootinit.exception.BusinessException;
import com.carry.springbootinit.model.entity.*;
import com.carry.springbootinit.service.*;
import com.carry.springbootinit.model.vo.device.DeviceRunTimeDateHistoryVO;
import com.carry.springbootinit.model.vo.device.DeviceRunTimeDateVO;
import com.carry.springbootinit.model.vo.echarts.OnlineDeviceInfo;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.Objects;

@Service
@RequiredArgsConstructor
public class EchartsServiceDomain {

    private final IDeviceService deviceService;

    private final IRegionService regionService;

    private final IProductService productService;

    private final IAttributeService attributeService;

    private final IProductAttributeService productAttributeService;

    private final IDeviceDataService deviceDataService;


    public List<OnlineDeviceInfo> getOnlineDevice() {
        QueryWrapper<Device> deviceQueryWrapper = new QueryWrapper<Device>()
                .eq(DatabaseConsts.DeviceTable.COLUMN_STATUS, DatabaseConsts.DeviceTable.STATUS_ONLINE);
        List<Device> deviceList = deviceService.list(deviceQueryWrapper);
        List<Long> regionIds =deviceList.stream().map(Device::getRegionId).toList();
        QueryWrapper<Region> regionQueryWrapper = new QueryWrapper<Region>()
                .in(DatabaseConsts.RegionTable.COLUMN_ID, regionIds);
        List<Region> regionList = regionService.list(regionQueryWrapper);
        List<String> addressList = regionList.stream().map(region -> {
            StringBuilder addressStringBuilder = new StringBuilder(
                    region.getProvince() + CommonConstant.SPACE + region.getCity()
                            + CommonConstant.SPACE + region.getArea());
            if (region.getStreet() != null)
                addressStringBuilder.append(CommonConstant.SPACE).append(region.getStreet());
            addressStringBuilder.append(CommonConstant.SPACE).append(region.getName());
            return addressStringBuilder.toString();
        }).toList();
        return deviceList.stream().map(device -> OnlineDeviceInfo.builder()
                .deviceId(device.getId())
                .deviceName(device.getName())
                .deviceDescription(device.getDescription())
                .deviceTopic(device.getTopic())
                .deviceStatus(device.getStatus())
                .address(addressList.get(regionIds.indexOf(device.getRegionId())))
                .build()).toList();
    }

    public List<DeviceRunTimeDateVO> getDeviceRuntimeDataToEcharts(Long deviceId) {
        Device device = deviceService.getById(deviceId);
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
                            .eq("deviceId", deviceId)// 设备ID匹配
                            .eq("attributeId", attributeId)
                            // 按时间倒序
                            .orderByDesc("timestamp")
                            // 只取第一条（某些数据库如MySQL支持LIMIT，也可以用first()方式）
                            .last("LIMIT 1"));
            if (latestData == null) {
                DeviceData deviceData = new DeviceData();
                deviceData.setDeviceId(deviceId);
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

    public List<DeviceRunTimeDateHistoryVO> getDeviceRuntimeDataHistory(Long deviceId) {
        Device device = deviceService.getById(deviceId);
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
                            .eq("deviceId", deviceId)
                            .eq("attributeId", attribute.getId())
                            .orderByDesc("timestamp")
                            .last("LIMIT 10")
            );
            // 5. 转为 List<ValueRecord>
            List<DeviceRunTimeDateHistoryVO.ValueRecord> records = deviceDataList.stream()
                    .filter(Objects::nonNull) // 过滤空值
                    .map(data -> new DeviceRunTimeDateHistoryVO.ValueRecord(
                            data.getValue(),
                            data.getTimestamp()))
                    .toList();
            deviceRunTimeDateHistoryVO.setRunTimeDate(records);
            deviceRunTimeDateHistoryVOList.add(deviceRunTimeDateHistoryVO);
        });
        return deviceRunTimeDateHistoryVOList;
    }
}
