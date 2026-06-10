// @ts-ignore
/* eslint-disable */
import { request } from '@umijs/max';

/** 添加设备 添加设备 POST /device/add */
export async function deviceAdd(body: API.DeviceAddRequest, options?: { [key: string]: any }) {
  return request<API.BaseResponseBoolean>('/device/add', {
    method: 'POST',
    headers: {
      'Content-Type': 'application/json',
    },
    data: body,
    ...(options || {}),
  });
}

/** 删除设备 删除设备 DELETE /device/delete/${param0} */
export async function deleteDevice(
  // 叠加生成的Param类型 (非body参数swagger默认没有生成对象)
  params: API.deleteDeviceParams,
  options?: { [key: string]: any },
) {
  const { id: param0, ...queryParams } = params;
  return request<API.BaseResponseBoolean>(`/device/delete/${param0}`, {
    method: 'DELETE',
    params: { ...queryParams },
    ...(options || {}),
  });
}

/** 获取设备运行数据 获取设备运行数据 GET /device/getRuntimeDate/${param0} */
export async function getRuntimeDate(
  // 叠加生成的Param类型 (非body参数swagger默认没有生成对象)
  params: API.getRuntimeDateParams,
  options?: { [key: string]: any },
) {
  const { id: param0, ...queryParams } = params;
  return request<API.BaseResponseListDeviceRunTimeDateVO>(`/device/getRuntimeDate/${param0}`, {
    method: 'GET',
    params: { ...queryParams },
    ...(options || {}),
  });
}

/** 获取设备单个属性的运行数据历史 获取设备单个属性的运行数据历史 POST /device/getRuntimeDate/history */
export async function getRuntimeDateHistoryByPage(
  body: API.DeviceRunTimeDateHistoryQueryRequest,
  options?: { [key: string]: any },
) {
  return request<API.BaseResponsePageDeviceRunTimeDateHistoryVO>('/device/getRuntimeDate/history', {
    method: 'POST',
    headers: {
      'Content-Type': 'application/json',
    },
    data: body,
    ...(options || {}),
  });
}

/** 获取设备运行数据历史 获取设备运行数据历史 GET /device/getRuntimeDate/history/${param0} */
export async function getRuntimeDateHistory(
  // 叠加生成的Param类型 (非body参数swagger默认没有生成对象)
  params: API.getRuntimeDateHistoryParams,
  options?: { [key: string]: any },
) {
  const { id: param0, ...queryParams } = params;
  return request<API.BaseResponseListDeviceRunTimeDateHistoryVO>(
    `/device/getRuntimeDate/history/${param0}`,
    {
      method: 'GET',
      params: { ...queryParams },
      ...(options || {}),
    },
  );
}

/** 获取设备列表 获取设备列表 GET /device/list */
export async function deviceList(options?: { [key: string]: any }) {
  return request<API.BaseResponseListDeviceListVO>('/device/list', {
    method: 'GET',
    ...(options || {}),
  });
}

/** 上线或者线下设备 上线或者线下设备 GET /device/onlineOrOffline/${param0} */
export async function onlineOrOfflineDevice(
  // 叠加生成的Param类型 (非body参数swagger默认没有生成对象)
  params: API.onlineOrOfflineDeviceParams,
  options?: { [key: string]: any },
) {
  const { id: param0, ...queryParams } = params;
  return request<API.BaseResponseBoolean>(`/device/onlineOrOffline/${param0}`, {
    method: 'GET',
    params: { ...queryParams },
    ...(options || {}),
  });
}

/** 更新设备 更新设备 POST /device/update */
export async function updateDevice(
  body: API.DeviceUpdateRequest,
  options?: { [key: string]: any },
) {
  return request<API.BaseResponseBoolean>('/device/update', {
    method: 'POST',
    headers: {
      'Content-Type': 'application/json',
    },
    data: body,
    ...(options || {}),
  });
}
