package com.carry.springbootinit.serviceDomin;

import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.carry.springbootinit.common.BeanCopyUtils;
import com.carry.springbootinit.common.ErrorCode;
import com.carry.springbootinit.exception.BusinessException;
import com.carry.springbootinit.model.dto.region.RegionAddRequest;
import com.carry.springbootinit.model.dto.region.RegionDeviceAddRequest;
import com.carry.springbootinit.model.dto.region.RegionDeviceDeleteRequest;
import com.carry.springbootinit.model.dto.region.RegionUpdateRequest;
import com.carry.springbootinit.model.entity.*;
import com.carry.springbootinit.service.*;
import com.carry.springbootinit.model.vo.region.RegionDeviceVO;
import com.carry.springbootinit.model.vo.region.RegionListVO;
import jakarta.annotation.Resource;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.BeanUtils;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@Slf4j
public class RegionServiceDomain {
    @Resource
    private IProvinceService provinceService;

    @Resource
    private ICityService cityService;

    @Resource
    private IStreetService streetService;

    @Resource
    private IAreaService areaService;

    @Resource
    private IRegionService regionService;

    @Resource
    private IRegionDeviceService regionDeviceService;

    @Resource
    private IDeviceService deviceService;


    public List<Province> getProvinceList() {
        return provinceService.list();
    }

    public List<City> getCityList(Long id) {
        List<City> cityList = cityService.list(new QueryWrapper<City>().eq("pid", id));
        if(cityList == null && cityList.size() == 0){
            throw new BusinessException(ErrorCode.NOT_FOUND_ERROR,"没有该省下的城市");
        }
        return cityList;
    }

    public List<Area> getAreaList(Long id) {
        List<Area> areaList = areaService.list(new QueryWrapper<Area>().eq("pid", id));
        if(areaList == null && areaList.size() == 0){
            throw new BusinessException(ErrorCode.NOT_FOUND_ERROR,"没有该市下的区域");
        }
        return areaList;
    }

    public List<Street> getStreetList(Long id) {
        List<Street> streetList = streetService.list(new QueryWrapper<Street>().eq("pid", id));
        if(streetList == null && streetList.size() == 0){
            throw new BusinessException(ErrorCode.NOT_FOUND_ERROR,"没有该区域下的街道");
        }
        return streetList;
    }

    @Transactional
    public Boolean add(RegionAddRequest regionAddRequest) {
        Region region = new Region();
        if(regionAddRequest.getProvinceId() == null)
            throw new BusinessException(ErrorCode.PARAMS_ERROR,"请选择省");
        if(regionAddRequest.getCityId() == null)
            throw new BusinessException(ErrorCode.PARAMS_ERROR,"请选择市");
        if(regionAddRequest.getAreaId() == null)
            throw new BusinessException(ErrorCode.PARAMS_ERROR,"请选择区域");
        Province province = provinceService.getById(regionAddRequest.getProvinceId());
        if (province== null) throw new BusinessException(ErrorCode.NOT_FOUND_ERROR, "没有该省");
        City city = cityService.getById(regionAddRequest.getCityId());
        if (city== null) throw new BusinessException(ErrorCode.NOT_FOUND_ERROR, "没有该市");
        Area area= areaService.getById(regionAddRequest.getAreaId());
        if (area== null)throw new BusinessException(ErrorCode.NOT_FOUND_ERROR, "没有该区域");
        if (regionAddRequest.getStreetId() != null){
            Street street = streetService.getById(regionAddRequest.getStreetId());
            if (street== null) throw new BusinessException(ErrorCode.NOT_FOUND_ERROR, "没有该街道");
            else {
                BeanUtils.copyProperties(regionAddRequest,region);
                region.setStreet(street.getName());
            }
        }else {
            BeanUtils.copyProperties(regionAddRequest,region);
            region.setStreetId(null);
            region.setStreet(null);
        }

        region.setProvince(province.getName());
        region.setCity(city.getName());
        region.setArea(area.getName());
        return regionService.save(region);
    }

    public List<RegionListVO> list() {
        List<Region> list = regionService.list();
        return BeanCopyUtils.copyList(list, RegionListVO.class);
    }

    public Boolean regionDeviceAdd(RegionDeviceAddRequest regionDeviceAddRequest) {
        Device device = deviceService.getById(regionDeviceAddRequest.getDeviceId());
        if(device == null){
            throw new BusinessException(ErrorCode.NOT_FOUND_ERROR,"没有该设备");
        }
        Region region = regionService.getById(regionDeviceAddRequest.getRegionId());
        if(region == null){
            throw new BusinessException(ErrorCode.NOT_FOUND_ERROR,"没有该区域");
        }
        return regionDeviceService.save(
                new RegionDevice().setRegionId(region.getId()).setDeviceId(device.getId()));
    }

    public Boolean delete(Long id) {
        List<Device> list = deviceService.list(new QueryWrapper<Device>().eq("regionId", id));
        if(list != null && list.size() != 0){
            throw new BusinessException(ErrorCode.SYSTEM_ERROR,"请先删除该区域下的设备");
        }
        return regionService.removeById(id);
    }

    public Boolean update(RegionUpdateRequest regionUpdateRequest) {
        Region region = new Region();
        BeanUtils.copyProperties(regionUpdateRequest, region);
        return regionService.updateById(region);
    }

    public Boolean deleteRegionDevice(RegionDeviceDeleteRequest regionDeviceDeleteRequest) {
        Region region = regionService.getById(regionDeviceDeleteRequest.getRegionId());
        if(region == null) throw new BusinessException(ErrorCode.NOT_FOUND_ERROR,"没有该区域");
        return regionDeviceService.remove(
                new QueryWrapper<RegionDevice>()
                        .eq("regionId", region.getId())
                        .eq("deviceId", regionDeviceDeleteRequest.getDeviceId()));
    }

    public List<RegionDeviceVO> getRegionDeviceList(Long regionId) {
        List<RegionDevice> regionDeviceList = regionDeviceService.list(
                new QueryWrapper<RegionDevice>().eq("regionId", regionId));
        List<Long> DeviceIdList = regionDeviceList.stream().map(RegionDevice::getDeviceId).toList();
        List<Device> deviceList = deviceService.listByIds(DeviceIdList);
        return deviceList.stream().map(device -> {
            RegionDeviceVO regionDeviceVO = new RegionDeviceVO();
            BeanUtils.copyProperties(device, regionDeviceVO);
            regionDeviceVO.setDeviceId(device.getId());
            regionDeviceVO.setName(device.getName());
            regionDeviceVO.setDescription(device.getDescription());
            regionDeviceVO.setStatus(device.getStatus());
            return regionDeviceVO;
        }).toList();
    }

    public RegionListVO getRegionById(Long regionId) {
        Region region = regionService.getById(regionId);
        if(region == null) throw new BusinessException(ErrorCode.NOT_FOUND_ERROR,"没有该区域");
        RegionListVO regionListVO = new RegionListVO();
        BeanUtils.copyProperties(regionListVO, region);
        return regionListVO;

    }
}
