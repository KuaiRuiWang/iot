package com.carry.springbootinit.model.vo.device;

import lombok.Data;

import java.io.Serial;
import java.io.Serializable;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.List;

@Data
public class DeviceRunTimeDateHistoryVO implements Serializable {
    @Serial
    private static final long serialVersionUID = 1L;

    private String name;

    private String valueName;

    private String unit;

    // 改为静态内部类，这样就不需要先有外部类实例
    @Data
    public static class ValueRecord {  // 推荐改个更有意义的类名，比如 ValueRecord 或 DataPoint
        private String value;       // 可以是 String 或 Integer，根据需求
        private String time;

        // 如果使用 Lombok，可以加上 @Data，或者手动写 getter/setter
        public ValueRecord(String value, LocalDateTime time) {
            this.value = value;
            this.time = time.format(DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss"));
        }
    }

    private List<ValueRecord> runTimeDate;
}
