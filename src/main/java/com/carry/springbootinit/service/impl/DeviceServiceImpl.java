package com.carry.springbootinit.service.impl;

import com.carry.springbootinit.model.entity.Device;
import com.carry.springbootinit.mapper.DeviceMapper;
import com.carry.springbootinit.service.IDeviceService;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import org.springframework.stereotype.Service;

/**
 * <p>
 * 设备表
 服务实现类
 * </p>
 *
 * @author wkr
 * @since 2025-08-18
 */
@Service
public class DeviceServiceImpl extends ServiceImpl<DeviceMapper, Device> implements IDeviceService {

}
