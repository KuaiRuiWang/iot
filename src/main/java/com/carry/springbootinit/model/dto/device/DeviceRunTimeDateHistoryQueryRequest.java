package com.carry.springbootinit.model.dto.device;

import com.carry.springbootinit.common.PageRequest;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;

@Data
@AllArgsConstructor
@NoArgsConstructor
public class DeviceRunTimeDateHistoryQueryRequest extends PageRequest {
    private Long deviceId;
    private Long attributeId;
    private LocalDateTime startTime;
    private LocalDateTime endTime;
}
