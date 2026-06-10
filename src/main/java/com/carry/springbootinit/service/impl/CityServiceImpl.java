package com.carry.springbootinit.service.impl;

import com.carry.springbootinit.model.entity.City;
import com.carry.springbootinit.mapper.CityMapper;
import com.carry.springbootinit.service.ICityService;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import org.springframework.stereotype.Service;

/**
 * <p>
 *  服务实现类
 * </p>
 *
 * @author wkr
 * @since 2025-08-18
 */
@Service
public class CityServiceImpl extends ServiceImpl<CityMapper, City> implements ICityService {

}
