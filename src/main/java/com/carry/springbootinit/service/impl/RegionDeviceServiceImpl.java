package com.carry.springbootinit.service.impl;

import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.carry.springbootinit.mapper.RegionDeviceMapper;
import com.carry.springbootinit.model.entity.RegionDevice;
import com.carry.springbootinit.service.IRegionDeviceService;
import org.springframework.stereotype.Service;

@Service
public class RegionDeviceServiceImpl extends ServiceImpl<RegionDeviceMapper, RegionDevice> implements IRegionDeviceService {
}
