package com.carry.springbootinit.model.vo.region;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import lombok.Data;

import java.io.Serializable;
import java.time.LocalDateTime;
@Data
public class RegionListVO implements Serializable {
    private static final long serialVersionUID = 1L;

    /**
     * ID
     */
    private Long id;

    /**
     * 区域名称
     */
    private String name;

    /**
     * 区域描述
     */
    private String description;

    /**
     * 省份ID
     */
    private Integer provinceId;

    /**
     * 省份
     */
    private String province;

    /**
     * 城市ID
     */
    private Integer cityId;

    /**
     * 城市
     */
    private String city;

    /**
     * 区ID
     */
    private Integer areaId;

    /**
     * 区
     */
    private String area;

    /**
     * 街道ID
     */
    private Integer streetId;

    /**
     * 街道
     */
    private String street;

    /**
     * 创建时间
     */
    private LocalDateTime createdTime;
}
