package com.carry.springbootinit.serviceDomin;

import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.carry.springbootinit.common.ErrorCode;
import com.carry.springbootinit.config.utils.SqlUtils;
import com.carry.springbootinit.constant.CommonConstant;
import com.carry.springbootinit.exception.ThrowUtils;
import com.carry.springbootinit.model.dto.operatordict.OperatorDictAddRequest;
import com.carry.springbootinit.model.dto.operatordict.OperatorDictQueryRequest;
import com.carry.springbootinit.model.dto.operatordict.OperatorDictUpdateRequest;
import com.carry.springbootinit.model.entity.OperatorDict;
import com.carry.springbootinit.service.IOperatorDictService;
import jakarta.annotation.Resource;
import org.apache.commons.lang3.ObjectUtils;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.BeanUtils;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.List;

@Service
public class OperatorDictServiceDomain {

    @Resource
    private IOperatorDictService operatorDictService;

    /**
     * 创建操作符字典
     *
     * @param operatorDictAddRequest 创建请求
     * @return 新创建的操作符字典ID
     */
    public Long addOperatorDict(OperatorDictAddRequest operatorDictAddRequest) {
        ThrowUtils.throwIf(operatorDictAddRequest == null, ErrorCode.PARAMS_ERROR);
        
        // 实体类和 DTO 进行转换
        OperatorDict operatorDict = new OperatorDict();
        BeanUtils.copyProperties(operatorDictAddRequest, operatorDict);
        
        // 数据校验
        validOperatorDict(operatorDict, true);
        
        // 检查编码是否重复
        QueryWrapper<OperatorDict> queryWrapper = new QueryWrapper<>();
        queryWrapper.eq("code", operatorDict.getCode());
        long count = operatorDictService.count(queryWrapper);
        ThrowUtils.throwIf(count > 0, ErrorCode.PARAMS_ERROR, "操作符编码已存在");
        
        // 设置创建时间
        operatorDict.setCreatedTime(LocalDateTime.now());
        
        // 写入数据库
        boolean result = operatorDictService.save(operatorDict);
        ThrowUtils.throwIf(!result, ErrorCode.OPERATION_ERROR);
        
        return operatorDict.getId();
    }

    /**
     * 删除操作符字典
     *
     * @param id 操作符字典ID
     * @return 是否删除成功
     */
    public Boolean deleteOperatorDict(Long id) {
        ThrowUtils.throwIf(id == null || id <= 0, ErrorCode.PARAMS_ERROR);
        
        // 判断是否存在
        OperatorDict oldOperatorDict = operatorDictService.getById(id);
        ThrowUtils.throwIf(oldOperatorDict == null, ErrorCode.NOT_FOUND_ERROR);
        
        // 操作数据库
        boolean result = operatorDictService.removeById(id);
        ThrowUtils.throwIf(!result, ErrorCode.OPERATION_ERROR);
        
        return true;
    }

    /**
     * 更新操作符字典
     *
     * @param operatorDictUpdateRequest 更新请求
     * @return 是否更新成功
     */
    public Boolean updateOperatorDict(OperatorDictUpdateRequest operatorDictUpdateRequest) {
        ThrowUtils.throwIf(operatorDictUpdateRequest == null || operatorDictUpdateRequest.getId() <= 0, ErrorCode.PARAMS_ERROR);
        
        // 实体类和 DTO 进行转换
        OperatorDict operatorDict = new OperatorDict();
        BeanUtils.copyProperties(operatorDictUpdateRequest, operatorDict);
        
        // 数据校验
        validOperatorDict(operatorDict, false);
        
        // 判断是否存在
        long id = operatorDictUpdateRequest.getId();
        OperatorDict oldOperatorDict = operatorDictService.getById(id);
        ThrowUtils.throwIf(oldOperatorDict == null, ErrorCode.NOT_FOUND_ERROR);
        
        // 检查编码是否重复（排除自己）
        if (StringUtils.isNotBlank(operatorDict.getCode())) {
            QueryWrapper<OperatorDict> queryWrapper = new QueryWrapper<>();
            queryWrapper.eq("code", operatorDict.getCode());
            queryWrapper.ne("id", id);
            long count = operatorDictService.count(queryWrapper);
            ThrowUtils.throwIf(count > 0, ErrorCode.PARAMS_ERROR, "操作符编码已存在");
        }
        
        // 操作数据库
        boolean result = operatorDictService.updateById(operatorDict);
        ThrowUtils.throwIf(!result, ErrorCode.OPERATION_ERROR);
        
        return true;
    }

    /**
     * 根据ID获取操作符字典
     *
     * @param id 操作符字典ID
     * @return 操作符字典
     */
    public OperatorDict getOperatorDictById(Long id) {
        ThrowUtils.throwIf(id == null || id <= 0, ErrorCode.PARAMS_ERROR);
        
        OperatorDict operatorDict = operatorDictService.getById(id);
        ThrowUtils.throwIf(operatorDict == null, ErrorCode.NOT_FOUND_ERROR);
        
        return operatorDict;
    }

    /**
     * 分页获取操作符字典列表
     *
     * @param operatorDictQueryRequest 查询请求
     * @return 分页结果
     */
    public Page<OperatorDict> listOperatorDictByPage(OperatorDictQueryRequest operatorDictQueryRequest) {
        long current = operatorDictQueryRequest.getCurrent();
        long size = operatorDictQueryRequest.getPageSize();
        
        // 查询数据库
        Page<OperatorDict> operatorDictPage = operatorDictService.page(new Page<>(current, size),
                getQueryWrapper(operatorDictQueryRequest));
        
        return operatorDictPage;
    }

    /**
     * 获取所有操作符字典列表
     *
     * @return 操作符字典列表
     */
    public List<OperatorDict> listOperatorDict() {
        return operatorDictService.list();
    }

    /**
     * 数据校验
     *
     * @param operatorDict 操作符字典
     * @param add 是否为创建操作
     */
    private void validOperatorDict(OperatorDict operatorDict, boolean add) {
        ThrowUtils.throwIf(operatorDict == null, ErrorCode.PARAMS_ERROR);
        
        String code = operatorDict.getCode();
        String symbol = operatorDict.getSymbol();
        String name = operatorDict.getName();
        
        // 创建数据时，参数不能为空
        if (add) {
            ThrowUtils.throwIf(StringUtils.isBlank(code), ErrorCode.PARAMS_ERROR, "操作符编码不能为空");
            ThrowUtils.throwIf(StringUtils.isBlank(symbol), ErrorCode.PARAMS_ERROR, "操作符符号不能为空");
            ThrowUtils.throwIf(StringUtils.isBlank(name), ErrorCode.PARAMS_ERROR, "操作符名称不能为空");
        }
        
        // 修改数据时，有参数则校验
        if (StringUtils.isNotBlank(code)) {
            ThrowUtils.throwIf(code.length() > 20, ErrorCode.PARAMS_ERROR, "操作符编码过长");
        }
        if (StringUtils.isNotBlank(symbol)) {
            ThrowUtils.throwIf(symbol.length() > 10, ErrorCode.PARAMS_ERROR, "操作符符号过长");
        }
        if (StringUtils.isNotBlank(name)) {
            ThrowUtils.throwIf(name.length() > 50, ErrorCode.PARAMS_ERROR, "操作符名称过长");
        }
        if (StringUtils.isNotBlank(operatorDict.getDescription())) {
            ThrowUtils.throwIf(operatorDict.getDescription().length() > 200, ErrorCode.PARAMS_ERROR, "描述过长");
        }
    }

    /**
     * 获取查询条件
     *
     * @param operatorDictQueryRequest 查询请求
     * @return 查询条件
     */
    private QueryWrapper<OperatorDict> getQueryWrapper(OperatorDictQueryRequest operatorDictQueryRequest) {
        QueryWrapper<OperatorDict> queryWrapper = new QueryWrapper<>();
        if (operatorDictQueryRequest == null) {
            return queryWrapper;
        }
        
        Long id = operatorDictQueryRequest.getId();
        String code = operatorDictQueryRequest.getCode();
        String symbol = operatorDictQueryRequest.getSymbol();
        String name = operatorDictQueryRequest.getName();
        String searchText = operatorDictQueryRequest.getSearchText();
        String sortField = operatorDictQueryRequest.getSortField();
        String sortOrder = operatorDictQueryRequest.getSortOrder();
        
        // 从多字段中搜索
        if (StringUtils.isNotBlank(searchText)) {
            queryWrapper.and(qw -> qw.like("name", searchText)
                    .or().like("code", searchText)
                    .or().like("description", searchText));
        }
        
        // 精确查询
        queryWrapper.eq(ObjectUtils.isNotEmpty(id), "id", id);
        queryWrapper.eq(StringUtils.isNotBlank(code), "code", code);
        queryWrapper.eq(StringUtils.isNotBlank(symbol), "symbol", symbol);
        
        // 模糊查询
        queryWrapper.like(StringUtils.isNotBlank(name), "name", name);
        
        // 排序规则
        queryWrapper.orderBy(SqlUtils.validSortField(sortField),
                sortOrder.equals(CommonConstant.SORT_ORDER_ASC),
                sortField);
        
        return queryWrapper;
    }
}
