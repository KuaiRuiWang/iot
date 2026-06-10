package com.carry.springbootinit.service.impl;

import com.carry.springbootinit.model.entity.Rule;
import com.carry.springbootinit.mapper.RuleMapper;
import com.carry.springbootinit.service.IRuleService;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import org.springframework.stereotype.Service;

/**
 * <p>
 * 规则表 服务实现类
 * </p>
 *
 * @author wkr
 * @since 2025-08-24
 */
@Service
public class RuleServiceImpl extends ServiceImpl<RuleMapper, Rule> implements IRuleService {

}
