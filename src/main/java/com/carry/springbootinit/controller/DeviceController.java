package com.carry.springbootinit.controller;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.carry.springbootinit.common.BaseResponse;
import com.carry.springbootinit.common.ResultUtils;
import com.carry.springbootinit.model.dto.device.DeviceAddRequest;
import com.carry.springbootinit.model.dto.device.DeviceRunTimeDateHistoryQueryRequest;
import com.carry.springbootinit.model.dto.device.DeviceUpdateRequest;
import com.carry.springbootinit.model.vo.device.DeviceListVO;
import com.carry.springbootinit.model.vo.device.DeviceRunTimeDateHistoryVO;
import com.carry.springbootinit.model.vo.device.DeviceRunTimeDateVO;
import com.carry.springbootinit.serviceDomin.DeviceServiceDomain;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.annotation.Resource;
import org.eclipse.paho.client.mqttv3.MqttException;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/device")
@Tag(name = "设备控制器")
public class DeviceController {
    @Resource
    private DeviceServiceDomain deviceServiceDomain;

    @PostMapping("/add")
    @Operation(summary = "添加设备", description = "添加设备")
    public BaseResponse<Boolean> deviceAdd(@RequestBody DeviceAddRequest deviceAddRequest) throws MqttException {
        return ResultUtils.success(deviceServiceDomain.add(deviceAddRequest));
    }

    @GetMapping("/list")
    @Operation(summary = "获取设备列表", description = "获取设备列表")
    public BaseResponse<List<DeviceListVO>> deviceList() {
        return ResultUtils.success(deviceServiceDomain.list());
    }

    @DeleteMapping("/delete/{id}")
    @Operation(summary = "删除设备", description = "删除设备")
    public BaseResponse<Boolean> deleteDevice(@PathVariable("id") Long id) {
        return ResultUtils.success(deviceServiceDomain.delete(id));
    }

    @PostMapping("/update")
    @Operation(summary = "更新设备", description = "更新设备")
    public BaseResponse<Boolean> updateDevice(@RequestBody DeviceUpdateRequest deviceUpdateRequest){
        return ResultUtils.success(deviceServiceDomain.update(deviceUpdateRequest));
    }

    @GetMapping("/onlineOrOffline/{id}")
    @Operation(summary = "上线或者线下设备", description = "上线或者线下设备")
    public BaseResponse<Boolean> onlineOrOfflineDevice(@PathVariable("id") Long id) {
        return ResultUtils.success(deviceServiceDomain.onlineOrOffline(id));
    }

    @GetMapping("/getRuntimeDate/{id}")
    @Operation(summary = "获取设备运行数据", description = "获取设备运行数据")
    public BaseResponse<List<DeviceRunTimeDateVO>> getRuntimeDate(@PathVariable("id") Long id) {
        return ResultUtils.success(deviceServiceDomain.getRuntimeDate(id));
    }

    @GetMapping("/getRuntimeDate/history/{id}")
    @Operation(summary = "获取设备运行数据历史", description = "获取设备运行数据历史")
    public BaseResponse<List<DeviceRunTimeDateHistoryVO>> getRuntimeDateHistory(@PathVariable("id") Long id) {
        return ResultUtils.success(deviceServiceDomain.getRuntimeDateHistory(id));
    }

    @PostMapping("/getRuntimeDate/history")
    @Operation(summary = "获取设备单个属性的运行数据历史", description = "获取设备单个属性的运行数据历史")
    public BaseResponse<Page<DeviceRunTimeDateHistoryVO>> getRuntimeDateHistoryByPage(
            @RequestBody DeviceRunTimeDateHistoryQueryRequest deviceRunTimeDateHistoryQueryRequest) {
        return ResultUtils.success(
                deviceServiceDomain.getRuntimeDateHistoryByPage(deviceRunTimeDateHistoryQueryRequest));
    }


}
