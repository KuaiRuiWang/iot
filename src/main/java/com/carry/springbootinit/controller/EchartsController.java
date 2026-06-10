package com.carry.springbootinit.controller;

import com.carry.springbootinit.common.BaseResponse;
import com.carry.springbootinit.common.ResultUtils;
import com.carry.springbootinit.model.vo.device.DeviceRunTimeDateHistoryVO;
import com.carry.springbootinit.model.vo.device.DeviceRunTimeDateVO;
import com.carry.springbootinit.model.vo.echarts.OnlineDeviceInfo;
import com.carry.springbootinit.serviceDomin.EchartsServiceDomain;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.annotation.Resource;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/echarts")
@Tag(name = "图表控制器")
public class EchartsController {

    @Resource
    private EchartsServiceDomain echartsServiceDomain;

    @GetMapping("/getOnlineDevice")
    @Operation(summary = "获取在线设备", description = "获取在线设备")
    public BaseResponse<List<OnlineDeviceInfo>> getOnlineDevice(){
        return ResultUtils.success(echartsServiceDomain.getOnlineDevice());
    }

    @GetMapping("/getDeviceRuntimeDataToEcharts/{deviceId}")
    @Operation(summary = "为Echarts表格获取设备运行数据", description = "为Echarts表格获取设备运行数据")
    public BaseResponse<List<DeviceRunTimeDateVO>> getDeviceRuntimeDataToEcharts(@PathVariable Long deviceId){
        return ResultUtils.success(echartsServiceDomain.getDeviceRuntimeDataToEcharts(deviceId));
    }

    @GetMapping("/getDeviceRuntimeDataHistory/{deviceId}")
    @Operation(summary = "为Echarts表格获取设备运行数据历史", description = "为Echarts表格获取设备运行数据历史")
    public BaseResponse<List<DeviceRunTimeDateHistoryVO>> getDeviceRuntimeDataHistoryToEcharts(@PathVariable Long deviceId){
        return ResultUtils.success(echartsServiceDomain.getDeviceRuntimeDataHistory(deviceId));
    }


}
