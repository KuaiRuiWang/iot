package com.carry.springbootinit.service.impl;

import com.carry.springbootinit.mapper.RegionMapper;
import com.carry.springbootinit.model.entity.Region;
import com.carry.springbootinit.service.IRegionService;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import org.springframework.stereotype.Service;

/**
 * <p>
 * 区域表 服务实现类
 * </p>
 *
 * @author wkr
 * @since 2025-08-18
 */
@Service
public class RegionServiceImpl extends ServiceImpl<RegionMapper, Region> implements IRegionService {

}
