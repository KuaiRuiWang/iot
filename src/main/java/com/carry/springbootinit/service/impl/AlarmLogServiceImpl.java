package com.carry.springbootinit.service.impl;

import com.carry.springbootinit.model.entity.AlarmLog;
import com.carry.springbootinit.mapper.AlarmLogMapper;
import com.carry.springbootinit.service.IAlarmLogService;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import org.springframework.stereotype.Service;

/**
 * <p>
 * 传感器报警日志表 服务实现类
 * </p>
 *
 * @author wkr
 * @since 2025-08-24
 */
@Service
public class AlarmLogServiceImpl extends ServiceImpl<AlarmLogMapper, AlarmLog> implements IAlarmLogService {

}
