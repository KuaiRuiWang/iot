declare namespace API {
  type AlarmLog = {
    /** 主键ID */
    id?: number;
    /** 设备ID */
    deviceId?: number;
    /** 属性ID */
    attributeId?: number;
    /** 属性名称 */
    attributeName?: string;
    /** 规则ID */
    ruleId?: number;
    /** 规则描述 */
    ruleDescription?: string;
    /** 报警触发时的实际数值 */
    value?: number;
    /** 报警阈值 */
    thresholdValue?: number;
    /** 比较操作符 */
    operator?: string;
    /** 报警消息 */
    warnMessage?: string;
    /** 报警触发时间 */
    triggeredTime?: string;
    /** 记录创建时间 */
    createdTime?: string;
    /** 记录更新时间 */
    updatedTime?: string;
  };

  type AlarmLogQueryRequest = {
    current?: number;
    pageSize?: number;
    sortField?: string;
    sortOrder?: string;
    /** 主键ID */
    id?: number;
    /** 设备ID */
    deviceId?: number;
    /** 属性ID */
    attributeId?: number;
    /** 属性名称 */
    attributeName?: string;
    /** 规则ID */
    ruleId?: number;
    /** 规则描述 */
    ruleDescription?: string;
    /** 比较操作符 */
    operator?: string;
    /** 报警消息 */
    warnMessage?: string;
    /** 报警触发时间开始 */
    triggeredTimeStart?: string;
    /** 报警触发时间结束 */
    triggeredTimeEnd?: string;
    /** 搜索文本 */
    searchText?: string;
  };

  type Area = {
    id?: number;
    name?: string;
    pid?: number;
  };

  type Attribute = {
    id?: number;
    name?: string;
    valueName?: string;
    unit?: string;
    dataType?: string;
  };

  type AttributeAddRequest = {
    name?: string;
    valueName?: string;
    unit?: string;
    dataType?: string;
  };

  type AttributeRuleVO = {
    ruleDescription?: string;
    thresholdValue?: number;
    code?: string;
    symbol?: string;
    operatorName?: string;
    operatorDescription?: string;
  };

  type Base64DownloadRequest = {
    base64?: string;
    format?: string;
  };

  type Base64PostRequest = {
    url?: string;
    base64?: string;
  };

  type Base64Request = {
    base64?: string;
  };

  type Base64ValidateRequest = {
    base64?: string;
  };

  type BaseResponseAlarmLog = {
    code?: number;
    data?: AlarmLog;
    message?: string;
  };

  type BaseResponseBoolean = {
    code?: number;
    data?: boolean;
    message?: string;
  };

  type BaseResponseInteger = {
    code?: number;
    data?: number;
    message?: string;
  };

  type BaseResponseListAlarmLog = {
    code?: number;
    data?: AlarmLog[];
    message?: string;
  };

  type BaseResponseListArea = {
    code?: number;
    data?: Area[];
    message?: string;
  };

  type BaseResponseListAttribute = {
    code?: number;
    data?: Attribute[];
    message?: string;
  };

  type BaseResponseListAttributeRuleVO = {
    code?: number;
    data?: AttributeRuleVO[];
    message?: string;
  };

  type BaseResponseListCity = {
    code?: number;
    data?: City[];
    message?: string;
  };

  type BaseResponseListDeviceListVO = {
    code?: number;
    data?: DeviceListVO[];
    message?: string;
  };

  type BaseResponseListDeviceRunTimeDateHistoryVO = {
    code?: number;
    data?: DeviceRunTimeDateHistoryVO[];
    message?: string;
  };

  type BaseResponseListDeviceRunTimeDateVO = {
    code?: number;
    data?: DeviceRunTimeDateVO[];
    message?: string;
  };

  type BaseResponseListMapStringObject = {
    code?: number;
    data?: Record<string, any>[];
    message?: string;
  };

  type BaseResponseListOnlineDeviceInfo = {
    code?: number;
    data?: OnlineDeviceInfo[];
    message?: string;
  };

  type BaseResponseListOperatorDict = {
    code?: number;
    data?: OperatorDict[];
    message?: string;
  };

  type BaseResponseListProductListVO = {
    code?: number;
    data?: ProductListVO[];
    message?: string;
  };

  type BaseResponseListProvince = {
    code?: number;
    data?: Province[];
    message?: string;
  };

  type BaseResponseListRegionDeviceVO = {
    code?: number;
    data?: RegionDeviceVO[];
    message?: string;
  };

  type BaseResponseListRegionListVO = {
    code?: number;
    data?: RegionListVO[];
    message?: string;
  };

  type BaseResponseListRuleVO = {
    code?: number;
    data?: RuleVO[];
    message?: string;
  };

  type BaseResponseListStreet = {
    code?: number;
    data?: Street[];
    message?: string;
  };

  type BaseResponseListString = {
    code?: number;
    data?: string[];
    message?: string;
  };

  type BaseResponseLoginUserVO = {
    code?: number;
    data?: LoginUserVO;
    message?: string;
  };

  type BaseResponseLong = {
    code?: number;
    data?: number;
    message?: string;
  };

  type BaseResponseMapStringObject = {
    code?: number;
    data?: Record<string, any>;
    message?: string;
  };

  type BaseResponseMapStringString = {
    code?: number;
    data?: Record<string, any>;
    message?: string;
  };

  type BaseResponseOperatorDict = {
    code?: number;
    data?: OperatorDict;
    message?: string;
  };

  type BaseResponsePageAlarmLog = {
    code?: number;
    data?: PageAlarmLog;
    message?: string;
  };

  type BaseResponsePageDeviceRunTimeDateHistoryVO = {
    code?: number;
    data?: PageDeviceRunTimeDateHistoryVO;
    message?: string;
  };

  type BaseResponsePageImageEdit = {
    code?: number;
    data?: PageImageEdit;
    message?: string;
  };

  type BaseResponsePageOperatorDict = {
    code?: number;
    data?: PageOperatorDict;
    message?: string;
  };

  type BaseResponsePagePost = {
    code?: number;
    data?: PagePost;
    message?: string;
  };

  type BaseResponsePagePostVO = {
    code?: number;
    data?: PagePostVO;
    message?: string;
  };

  type BaseResponsePageRuleVO = {
    code?: number;
    data?: PageRuleVO;
    message?: string;
  };

  type BaseResponsePageUser = {
    code?: number;
    data?: PageUser;
    message?: string;
  };

  type BaseResponsePageUserVO = {
    code?: number;
    data?: PageUserVO;
    message?: string;
  };

  type BaseResponsePostVO = {
    code?: number;
    data?: PostVO;
    message?: string;
  };

  type BaseResponseRegionListVO = {
    code?: number;
    data?: RegionListVO;
    message?: string;
  };

  type BaseResponseRuleVO = {
    code?: number;
    data?: RuleVO;
    message?: string;
  };

  type BaseResponseString = {
    code?: number;
    data?: string;
    message?: string;
  };

  type BaseResponseUser = {
    code?: number;
    data?: User;
    message?: string;
  };

  type BaseResponseUserVO = {
    code?: number;
    data?: UserVO;
    message?: string;
  };

  type batchImageToBase64Params = {
    /** 图片文件数组 */
    files: string[];
  };

  type bucketExistsParams = {
    /** 存储桶名称 */
    bucketName: string;
  };

  type checkParams = {
    timestamp: string;
    nonce: string;
    signature: string;
    echostr: string;
  };

  type City = {
    id?: number;
    name?: string;
    pid?: number;
  };

  type copyObjectParams = {
    /** 源存储桶名称 */
    sourceBucket: string;
    /** 源对象名称 */
    sourceObject: string;
    /** 目标存储桶名称 */
    destinationBucket: string;
    /** 目标对象名称 */
    destinationObject: string;
  };

  type createBucketParams = {
    /** 存储桶名称 */
    bucketName: string;
  };

  type deleteAttributeParams = {
    id: number;
  };

  type deleteDeviceParams = {
    id: number;
  };

  type deleteFileParams = {
    /** 存储桶名称 */
    bucketName: string;
    /** 对象名称 */
    objectName: string;
  };

  type deleteObjectsParams = {
    /** 存储桶名称 */
    bucketName: string;
  };

  type deleteProductParams = {
    id: number;
  };

  type deleteRegionParams = {
    id: number;
  };

  type DeleteRequest = {
    id?: number;
  };

  type deleteRuleParams = {
    /** 规则ID */
    id: number;
  };

  type DeviceAddRequest = {
    name?: string;
    description?: string;
    productId?: number;
    regionId?: number;
  };

  type DeviceListVO = {
    id?: number;
    name?: string;
    description?: string;
    regionName?: string;
    regionId?: number;
    productName?: string;
    productId?: number;
    attributes?: Attribute[];
    topic?: string;
    status?: number;
    createTime?: string;
  };

  type DeviceRunTimeDateHistoryQueryRequest = {
    current?: number;
    pageSize?: number;
    sortField?: string;
    sortOrder?: string;
    deviceId?: number;
    attributeId?: number;
    startTime?: string;
    endTime?: string;
  };

  type DeviceRunTimeDateHistoryVO = {
    name?: string;
    valueName?: string;
    unit?: string;
    runTimeDate?: ValueRecord[];
  };

  type DeviceRunTimeDateVO = {
    name?: string;
    valueName?: string;
    unit?: string;
    value?: string;
    attributeId?: number;
  };

  type DeviceUpdateRequest = {
    id?: number;
    name?: string;
    regionId?: number;
    description?: string;
  };

  type downloadFileParams = {
    /** 存储桶名称 */
    bucketName: string;
    /** 对象名称 */
    objectName: string;
  };

  type getAlarmLogByIdParams = {
    /** 报警日志ID */
    id: number;
  };

  type getAreaListParams = {
    id: number;
  };

  type getAttributeListByIdsParams = {
    ids: number[];
  };

  type getAttributeRuleParams = {
    attributeId: number;
  };

  type getBucketStatsParams = {
    /** 存储桶名称 */
    bucketName: string;
  };

  type getCityListParams = {
    id: number;
  };

  type getDeviceRuntimeDataHistoryToEchartsParams = {
    deviceId: number;
  };

  type getDeviceRuntimeDataToEchartsParams = {
    deviceId: number;
  };

  type getFileUrlParams = {
    /** 存储桶名称 */
    bucketName: string;
    /** 对象名称 */
    objectName: string;
  };

  type getObjectInfoParams = {
    /** 存储桶名称 */
    bucketName: string;
    /** 对象名称 */
    objectName: string;
  };

  type getOperatorDictByIdParams = {
    /** 操作符字典ID */
    id: number;
  };

  type getPostVOByIdParams = {
    id: number;
  };

  type getRegionByIdParams = {
    regionId: number;
  };

  type getRegionDeviceListParams = {
    regionId: number;
  };

  type getRuleByIdParams = {
    /** 规则ID */
    id: number;
  };

  type getRuntimeDateHistoryParams = {
    id: number;
  };

  type getRuntimeDateParams = {
    id: number;
  };

  type getStreetListParams = {
    id: number;
  };

  type getTempFileUrlParams = {
    /** 存储桶名称 */
    bucketName: string;
    /** 对象名称 */
    objectName: string;
    /** 过期时间（秒） */
    expires?: number;
  };

  type getUserByIdParams = {
    id: number;
  };

  type getUserVOByIdParams = {
    id: number;
  };

  type imagEditByApiByIdParams = {
    id: number;
  };

  type imagEditByGwenVlParams = {
    id: number;
  };

  type ImageEdit = {
    id?: number;
    originalImageUrl?: string;
    deviceId?: number;
    deviceInfo?: string;
    createdTime?: string;
    updatedTime?: string;
    markedImageUrl?: string;
  };

  type imageEditParams = {
    id: number;
  };

  type ImageEditQueryRequest = {
    current?: number;
    pageSize?: number;
    sortField?: string;
    sortOrder?: string;
    /** 主键ID */
    id?: number;
    /** 设备ID */
    deviceId?: number;
    /** 设备信息 */
    deviceInfo?: string;
  };

  type listObjectsParams = {
    /** 存储桶名称 */
    bucketName: string;
    /** 对象名称前缀 */
    prefix?: string;
    /** 是否递归列出 */
    recursive?: boolean;
  };

  type LoginUserVO = {
    id?: number;
    userName?: string;
    userAvatar?: string;
    userProfile?: string;
    userRole?: string;
    createTime?: string;
    updateTime?: string;
  };

  type objectExistsParams = {
    /** 存储桶名称 */
    bucketName: string;
    /** 对象名称 */
    objectName: string;
  };

  type OnlineDeviceInfo = {
    deviceId?: number;
    deviceName?: string;
    deviceDescription?: string;
    deviceTopic?: string;
    deviceStatus?: number;
    address?: string;
  };

  type onlineOrOfflineDeviceParams = {
    id: number;
  };

  type OperatorDict = {
    /** 主键ID */
    id?: number;
    /** 操作符编码 */
    code?: string;
    /** 操作符符号 */
    symbol?: string;
    /** 操作符显示名称 */
    name?: string;
    /** 描述 */
    description?: string;
    /** 创建时间 */
    createdTime?: string;
  };

  type OperatorDictAddRequest = {
    /** 操作符编码 */
    code: string;
    /** 操作符符号 */
    symbol: string;
    /** 操作符名称 */
    name: string;
    /** 描述 */
    description?: string;
  };

  type OperatorDictQueryRequest = {
    current?: number;
    pageSize?: number;
    sortField?: string;
    sortOrder?: string;
    /** 操作符字典ID */
    id?: number;
    /** 操作符编码 */
    code?: string;
    /** 操作符符号 */
    symbol?: string;
    /** 操作符显示名称 */
    name?: string;
    /** 搜索词，支持模糊搜索name、code、description */
    searchText?: string;
  };

  type OperatorDictUpdateRequest = {
    /** 操作符字典ID */
    id: number;
    /** 操作符编码 */
    code?: string;
    /** 操作符符号 */
    symbol?: string;
    /** 操作符名称 */
    name?: string;
    /** 描述 */
    description?: string;
  };

  type OrderItem = {
    column?: string;
    asc?: boolean;
  };

  type PageAlarmLog = {
    records?: AlarmLog[];
    total?: number;
    size?: number;
    current?: number;
    orders?: OrderItem[];
    optimizeCountSql?: PageAlarmLog;
    searchCount?: PageAlarmLog;
    optimizeJoinOfCountSql?: boolean;
    maxLimit?: number;
    countId?: string;
    pages?: number;
  };

  type PageDeviceRunTimeDateHistoryVO = {
    records?: DeviceRunTimeDateHistoryVO[];
    total?: number;
    size?: number;
    current?: number;
    orders?: OrderItem[];
    optimizeCountSql?: PageDeviceRunTimeDateHistoryVO;
    searchCount?: PageDeviceRunTimeDateHistoryVO;
    optimizeJoinOfCountSql?: boolean;
    maxLimit?: number;
    countId?: string;
    pages?: number;
  };

  type PageImageEdit = {
    records?: ImageEdit[];
    total?: number;
    size?: number;
    current?: number;
    orders?: OrderItem[];
    optimizeCountSql?: PageImageEdit;
    searchCount?: PageImageEdit;
    optimizeJoinOfCountSql?: boolean;
    maxLimit?: number;
    countId?: string;
    pages?: number;
  };

  type PageOperatorDict = {
    records?: OperatorDict[];
    total?: number;
    size?: number;
    current?: number;
    orders?: OrderItem[];
    optimizeCountSql?: PageOperatorDict;
    searchCount?: PageOperatorDict;
    optimizeJoinOfCountSql?: boolean;
    maxLimit?: number;
    countId?: string;
    pages?: number;
  };

  type PagePost = {
    records?: Post[];
    total?: number;
    size?: number;
    current?: number;
    orders?: OrderItem[];
    optimizeCountSql?: PagePost;
    searchCount?: PagePost;
    optimizeJoinOfCountSql?: boolean;
    maxLimit?: number;
    countId?: string;
    pages?: number;
  };

  type PagePostVO = {
    records?: PostVO[];
    total?: number;
    size?: number;
    current?: number;
    orders?: OrderItem[];
    optimizeCountSql?: PagePostVO;
    searchCount?: PagePostVO;
    optimizeJoinOfCountSql?: boolean;
    maxLimit?: number;
    countId?: string;
    pages?: number;
  };

  type PageRuleVO = {
    records?: RuleVO[];
    total?: number;
    size?: number;
    current?: number;
    orders?: OrderItem[];
    optimizeCountSql?: PageRuleVO;
    searchCount?: PageRuleVO;
    optimizeJoinOfCountSql?: boolean;
    maxLimit?: number;
    countId?: string;
    pages?: number;
  };

  type PageUser = {
    records?: User[];
    total?: number;
    size?: number;
    current?: number;
    orders?: OrderItem[];
    optimizeCountSql?: PageUser;
    searchCount?: PageUser;
    optimizeJoinOfCountSql?: boolean;
    maxLimit?: number;
    countId?: string;
    pages?: number;
  };

  type PageUserVO = {
    records?: UserVO[];
    total?: number;
    size?: number;
    current?: number;
    orders?: OrderItem[];
    optimizeCountSql?: PageUserVO;
    searchCount?: PageUserVO;
    optimizeJoinOfCountSql?: boolean;
    maxLimit?: number;
    countId?: string;
    pages?: number;
  };

  type Post = {
    id?: number;
    title?: string;
    content?: string;
    tags?: string;
    thumbNum?: number;
    favourNum?: number;
    userId?: number;
    createTime?: string;
    updateTime?: string;
    isDelete?: number;
  };

  type PostAddRequest = {
    title?: string;
    content?: string;
    tags?: string[];
  };

  type PostEditRequest = {
    id?: number;
    title?: string;
    content?: string;
    tags?: string[];
  };

  type PostFavourAddRequest = {
    postId?: number;
  };

  type PostFavourQueryRequest = {
    current?: number;
    pageSize?: number;
    sortField?: string;
    sortOrder?: string;
    postQueryRequest?: PostQueryRequest;
    userId?: number;
  };

  type PostQueryRequest = {
    current?: number;
    pageSize?: number;
    sortField?: string;
    sortOrder?: string;
    id?: number;
    notId?: number;
    searchText?: string;
    title?: string;
    content?: string;
    tags?: string[];
    orTags?: string[];
    userId?: number;
    favourUserId?: number;
  };

  type PostThumbAddRequest = {
    postId?: number;
  };

  type PostUpdateRequest = {
    id?: number;
    title?: string;
    content?: string;
    tags?: string[];
  };

  type PostVO = {
    id?: number;
    title?: string;
    content?: string;
    thumbNum?: number;
    favourNum?: number;
    userId?: number;
    createTime?: string;
    updateTime?: string;
    tagList?: string[];
    user?: UserVO;
    hasThumb?: boolean;
    hasFavour?: boolean;
  };

  type ProductAddRequest = {
    name?: string;
    attributeIds?: number[];
  };

  type ProductListVO = {
    id?: number;
    name?: string;
    attributes?: Attribute[];
  };

  type ProductUpdateRequest = {
    id?: number;
    name?: string;
    attributeIds?: number[];
  };

  type Province = {
    id?: number;
    name?: string;
  };

  type publishAdvancedParams = {
    topic: string;
    message: string;
    qos?: number;
    retained?: boolean;
  };

  type publishParams = {
    topic: string;
    message: string;
  };

  type RegionAddRequest = {
    name?: string;
    description?: string;
    provinceId?: number;
    cityId?: number;
    areaId?: number;
    streetId?: number;
  };

  type RegionDeviceAddRequest = {
    regionId?: number;
    deviceId?: number;
  };

  type RegionDeviceDeleteRequest = {
    regionId?: number;
    deviceId?: number;
  };

  type RegionDeviceVO = {
    name?: string;
    description?: string;
    status?: number;
    deviceId?: number;
  };

  type RegionListVO = {
    id?: number;
    name?: string;
    description?: string;
    provinceId?: number;
    province?: string;
    cityId?: number;
    city?: string;
    areaId?: number;
    area?: string;
    streetId?: number;
    street?: string;
    createdTime?: string;
  };

  type RegionUpdateRequest = {
    id?: number;
    name?: string;
    description?: string;
    provinceId?: number;
    cityId?: number;
    areaId?: number;
    streetId?: number;
  };

  type RuleAddRequest = {
    /** 属性ID */
    attributeId: number;
    /** 规则描述 */
    description: string;
    /** 临界值 */
    thresholdValue: number;
    /** 比较方式ID */
    operatorId: number;
    /** 报警信息 */
    warn?: string;
  };

  type RuleQueryRequest = {
    current?: number;
    pageSize?: number;
    sortField?: string;
    sortOrder?: string;
    /** 规则ID */
    id?: number;
    /** 属性ID */
    attributeId?: number;
    /** 规则描述 */
    description?: string;
    /** 临界值 */
    thresholdValue?: number;
    /** 比较方式ID */
    operatorId?: number;
    /** 报警信息 */
    warn?: string;
    /** 搜索文本，用于模糊搜索描述和报警信息 */
    searchText?: string;
  };

  type RuleUpdateRequest = {
    /** 规则ID */
    id: number;
    /** 属性ID */
    attributeId?: number;
    /** 规则描述 */
    description?: string;
    /** 临界值 */
    thresholdValue?: number;
    /** 比较方式ID */
    operatorId?: number;
    /** 报警信息 */
    warn?: string;
  };

  type RuleVO = {
    /** 规则ID */
    id?: number;
    /** 属性ID */
    attributeId?: number;
    /** 规则描述 */
    description?: string;
    /** 临界值 */
    thresholdValue?: number;
    /** 比较方式ID */
    operatorId?: number;
    /** 报警信息 */
    warn?: string;
    /** 创建时间 */
    createdTime?: string;
    /** 更新时间 */
    updatedTime?: string;
    /** 操作符编码 */
    operatorCode?: string;
    /** 操作符符号 */
    operatorSymbol?: string;
    /** 操作符名称 */
    operatorName?: string;
    /** 操作符描述 */
    operatorDescription?: string;
  };

  type Street = {
    id?: number;
    name?: string;
    pid?: number;
  };

  type subscribeAdvancedParams = {
    topic: string;
    qos?: number;
  };

  type subscribeParams = {
    topic: string;
  };

  type unsubscribeParams = {
    topic: string;
  };

  type uploadFile1Params = {
    uploadFileRequest: UploadFileRequest;
  };

  type uploadFileParams = {
    /** 存储桶名称 */
    bucketName?: string;
    /** 对象名称 */
    objectName?: string;
  };

  type UploadFileRequest = {
    biz?: string;
  };

  type User = {
    id?: number;
    userAccount?: string;
    userPassword?: string;
    unionId?: string;
    mpOpenId?: string;
    userName?: string;
    userAvatar?: string;
    userProfile?: string;
    userRole?: string;
    createTime?: string;
    updateTime?: string;
    isDelete?: number;
  };

  type UserAddRequest = {
    userName?: string;
    userAccount?: string;
    userAvatar?: string;
    userRole?: string;
  };

  type userLoginByWxOpenParams = {
    code: string;
  };

  type UserLoginRequest = {
    userAccount?: string;
    userPassword?: string;
  };

  type UserQueryRequest = {
    current?: number;
    pageSize?: number;
    sortField?: string;
    sortOrder?: string;
    id?: number;
    unionId?: string;
    mpOpenId?: string;
    userName?: string;
    userProfile?: string;
    userRole?: string;
  };

  type UserRegisterRequest = {
    userAccount?: string;
    userPassword?: string;
    checkPassword?: string;
  };

  type UserUpdateMyRequest = {
    userName?: string;
    userAvatar?: string;
    userProfile?: string;
  };

  type UserUpdateRequest = {
    id?: number;
    userName?: string;
    userAvatar?: string;
    userProfile?: string;
    userRole?: string;
  };

  type UserVO = {
    id?: number;
    userName?: string;
    userAvatar?: string;
    userProfile?: string;
    userRole?: string;
    createTime?: string;
  };

  type ValueRecord = {
    value?: string;
    time?: string;
  };
}
