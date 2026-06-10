package com.carry.springbootinit.service.impl;

import com.carry.springbootinit.model.entity.DeviceData;
import com.carry.springbootinit.mapper.DeviceDataMapper;
import com.carry.springbootinit.service.IDeviceDataService;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import org.springframework.stereotype.Service;

/**
 * <p>
 * 设备运行数据 服务实现类
 * </p>
 *
 * @author wkr
 * @since 2025-08-18
 */
@Service
public class DeviceDataServiceImpl extends ServiceImpl<DeviceDataMapper, DeviceData> implements IDeviceDataService {

}
