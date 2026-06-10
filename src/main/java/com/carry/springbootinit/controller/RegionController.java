package com.carry.springbootinit.controller;

import com.carry.springbootinit.common.BaseResponse;
import com.carry.springbootinit.common.ResultUtils;
import com.carry.springbootinit.model.dto.region.RegionAddRequest;
import com.carry.springbootinit.model.dto.region.RegionDeviceAddRequest;
import com.carry.springbootinit.model.dto.region.RegionDeviceDeleteRequest;
import com.carry.springbootinit.model.dto.region.RegionUpdateRequest;
import com.carry.springbootinit.model.entity.Area;
import com.carry.springbootinit.model.entity.City;
import com.carry.springbootinit.model.entity.Province;
import com.carry.springbootinit.model.entity.Street;
import com.carry.springbootinit.model.vo.region.RegionDeviceVO;
import com.carry.springbootinit.model.vo.region.RegionListVO;
import com.carry.springbootinit.serviceDomin.RegionServiceDomain;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.annotation.Resource;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/region")
@Tag(name = "区域控制器")
public class RegionController {

    @Resource
    private RegionServiceDomain regionServiceDomain;

    @GetMapping("/province")
    @Operation(summary = "获取省份列表", description = "获取省份列表")
    public BaseResponse<List<Province>> getProvinceList() {
        return ResultUtils.success(regionServiceDomain.getProvinceList());
    }

    @GetMapping("/city/{id}")
    @Operation(summary = "获取城市列表", description = "获取城市列表")
    public BaseResponse<List<City>> getCityList(@PathVariable("id") Long id) {
        return ResultUtils.success(regionServiceDomain.getCityList(id));
    }

    @GetMapping("/area/{id}")
    @Operation(summary = "获取区列表", description = "获取区列表")
    public BaseResponse<List<Area>> getAreaList(@PathVariable("id") Long id) {
        return ResultUtils.success(regionServiceDomain.getAreaList(id));
    }

    @GetMapping("/street/{id}")
    @Operation(summary = "获取街道列表", description = "获取街道列表")
    public BaseResponse<List<Street>> getStreetList(@PathVariable("id") Long id) {
        return ResultUtils.success(regionServiceDomain.getStreetList(id));
    }

    @PostMapping("/add")
    @Operation(summary = "添加区域", description = "添加区域")
    public BaseResponse<Boolean> addRegion(@RequestBody RegionAddRequest regionAddRequest) {
        return ResultUtils.success(regionServiceDomain.add(regionAddRequest));
    }

    @GetMapping("/list")
    @Operation(summary = "获取区域列表", description = "获取区域列表")
    public BaseResponse<List<RegionListVO>> getRegionList() {
        return ResultUtils.success(regionServiceDomain.list());
    }

    @GetMapping("/getRegionById/{regionId}")
    @Operation(summary = "获取区域信息", description = "获取区域信息")
    public BaseResponse<RegionListVO> getRegionById(@PathVariable("regionId") Long regionId) {
        return ResultUtils.success(regionServiceDomain.getRegionById(regionId));
    }

    @GetMapping("/device/list/{regionId}")
    @Operation(summary = "获取区域设备列表", description = "获取区域设备列表")
    public BaseResponse<List<RegionDeviceVO>> getRegionDeviceList(@PathVariable("regionId") Long regionId) {
        return ResultUtils.success(regionServiceDomain.getRegionDeviceList(regionId));
    }

    @PostMapping("/device/add")
    @Operation(summary = "为区域添加设备", description = "添加设备")
    public BaseResponse<Boolean> regionDeviceAdd(@RequestBody RegionDeviceAddRequest regionDeviceAddRequest) {
        return ResultUtils.success(regionServiceDomain.regionDeviceAdd(regionDeviceAddRequest));
    }

    @PostMapping("/device/delete")
    @Operation(summary = "删除区域设备", description = "删除区域设备")
    public BaseResponse<Boolean> deleteRegionDevice(@RequestBody RegionDeviceDeleteRequest regionDeviceDeleteRequest) {
        return ResultUtils.success(regionServiceDomain.deleteRegionDevice(regionDeviceDeleteRequest));
    }

    @DeleteMapping("/delete/{id}")
    @Operation(summary = "删除区域", description = "删除区域")
    public BaseResponse<Boolean> deleteRegion(@PathVariable("id") Long id) {
        return ResultUtils.success(regionServiceDomain.delete(id));
    }

    @PostMapping("/update")
    @Operation(summary = "修改区域信息", description = "更新区域")
    public BaseResponse<Boolean> updateRegion(@RequestBody RegionUpdateRequest regionUpdateRequest) {
        return ResultUtils.success(regionServiceDomain.update(regionUpdateRequest));
    }

}
