package com.carry.springbootinit.constant;

public class DatabaseConsts {
    /**
     * shebei
     */
    public static class DeviceTable {
        public static final String COLUMN_ID = "id"; // 主键
        public static final String COLUMN_NAME = "name"; // 设备名称
        public static final String COLUMN_DESCRIPTION = "description"; // 设备描述
        public static final String COLUMN_REGION_ID = "regionId"; // 设备所属区域ID
        public static final String COLUMN_PRODUCT_ID = "productId"; // 设备所属产品
        public static final String COLUMN_TOPIC = "topic"; // 设备所属主题
        public static final String COLUMN_CREATED_TIME = "createdTime"; // 创建时间
        public static final String COLUMN_UPDATED_TIME = "updatedTime"; // 更新时间
        public static final String COLUMN_STATUS = "status"; // 设备状态：0-离线，1-在线
        public static final String STATUS_OFFLINE = "0";
        public static final String STATUS_ONLINE = "1";

        public static final String COLUMN_IS_DELETE = "isDelete"; // 逻辑删除
    }

    public static class RegionTable {
        public static final String COLUMN_ID = "id";
        public static final String COLUMN_NAME = "name";
        public static final String COLUMN_DESCRIPTION = "description";
        public static final String COLUMN_PARENT_ID = "parentId";
    }
}
