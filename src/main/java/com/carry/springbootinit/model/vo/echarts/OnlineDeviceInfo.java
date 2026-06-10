package com.carry.springbootinit.model.vo.echarts;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;

@Data
@AllArgsConstructor
@NoArgsConstructor
@Builder
public class OnlineDeviceInfo {
    private Long deviceId;
    private String deviceName;
    private String deviceDescription;
    private String deviceTopic;
    private Integer deviceStatus;
    private String address;
}
