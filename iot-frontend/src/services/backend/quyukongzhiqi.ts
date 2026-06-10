// @ts-ignore
/* eslint-disable */
import { request } from '@umijs/max';

/** 添加区域 添加区域 POST /region/add */
export async function addRegion(body: API.RegionAddRequest, options?: { [key: string]: any }) {
  return request<API.BaseResponseBoolean>('/region/add', {
    method: 'POST',
    headers: {
      'Content-Type': 'application/json',
    },
    data: body,
    ...(options || {}),
  });
}

/** 获取区列表 获取区列表 GET /region/area/${param0} */
export async function getAreaList(
  // 叠加生成的Param类型 (非body参数swagger默认没有生成对象)
  params: API.getAreaListParams,
  options?: { [key: string]: any },
) {
  const { id: param0, ...queryParams } = params;
  return request<API.BaseResponseListArea>(`/region/area/${param0}`, {
    method: 'GET',
    params: { ...queryParams },
    ...(options || {}),
  });
}

/** 获取城市列表 获取城市列表 GET /region/city/${param0} */
export async function getCityList(
  // 叠加生成的Param类型 (非body参数swagger默认没有生成对象)
  params: API.getCityListParams,
  options?: { [key: string]: any },
) {
  const { id: param0, ...queryParams } = params;
  return request<API.BaseResponseListCity>(`/region/city/${param0}`, {
    method: 'GET',
    params: { ...queryParams },
    ...(options || {}),
  });
}

/** 删除区域 删除区域 DELETE /region/delete/${param0} */
export async function deleteRegion(
  // 叠加生成的Param类型 (非body参数swagger默认没有生成对象)
  params: API.deleteRegionParams,
  options?: { [key: string]: any },
) {
  const { id: param0, ...queryParams } = params;
  return request<API.BaseResponseBoolean>(`/region/delete/${param0}`, {
    method: 'DELETE',
    params: { ...queryParams },
    ...(options || {}),
  });
}

/** 为区域添加设备 添加设备 POST /region/device/add */
export async function regionDeviceAdd(
  body: API.RegionDeviceAddRequest,
  options?: { [key: string]: any },
) {
  return request<API.BaseResponseBoolean>('/region/device/add', {
    method: 'POST',
    headers: {
      'Content-Type': 'application/json',
    },
    data: body,
    ...(options || {}),
  });
}

/** 删除区域设备 删除区域设备 POST /region/device/delete */
export async function deleteRegionDevice(
  body: API.RegionDeviceDeleteRequest,
  options?: { [key: string]: any },
) {
  return request<API.BaseResponseBoolean>('/region/device/delete', {
    method: 'POST',
    headers: {
      'Content-Type': 'application/json',
    },
    data: body,
    ...(options || {}),
  });
}

/** 获取区域设备列表 获取区域设备列表 GET /region/device/list/${param0} */
export async function getRegionDeviceList(
  // 叠加生成的Param类型 (非body参数swagger默认没有生成对象)
  params: API.getRegionDeviceListParams,
  options?: { [key: string]: any },
) {
  const { regionId: param0, ...queryParams } = params;
  return request<API.BaseResponseListRegionDeviceVO>(`/region/device/list/${param0}`, {
    method: 'GET',
    params: { ...queryParams },
    ...(options || {}),
  });
}

/** 获取区域信息 获取区域信息 GET /region/getRegionById/${param0} */
export async function getRegionById(
  // 叠加生成的Param类型 (非body参数swagger默认没有生成对象)
  params: API.getRegionByIdParams,
  options?: { [key: string]: any },
) {
  const { regionId: param0, ...queryParams } = params;
  return request<API.BaseResponseRegionListVO>(`/region/getRegionById/${param0}`, {
    method: 'GET',
    params: { ...queryParams },
    ...(options || {}),
  });
}

/** 获取区域列表 获取区域列表 GET /region/list */
export async function getRegionList(options?: { [key: string]: any }) {
  return request<API.BaseResponseListRegionListVO>('/region/list', {
    method: 'GET',
    ...(options || {}),
  });
}

/** 获取省份列表 获取省份列表 GET /region/province */
export async function getProvinceList(options?: { [key: string]: any }) {
  return request<API.BaseResponseListProvince>('/region/province', {
    method: 'GET',
    ...(options || {}),
  });
}

/** 获取街道列表 获取街道列表 GET /region/street/${param0} */
export async function getStreetList(
  // 叠加生成的Param类型 (非body参数swagger默认没有生成对象)
  params: API.getStreetListParams,
  options?: { [key: string]: any },
) {
  const { id: param0, ...queryParams } = params;
  return request<API.BaseResponseListStreet>(`/region/street/${param0}`, {
    method: 'GET',
    params: { ...queryParams },
    ...(options || {}),
  });
}

/** 修改区域信息 更新区域 POST /region/update */
export async function updateRegion(
  body: API.RegionUpdateRequest,
  options?: { [key: string]: any },
) {
  return request<API.BaseResponseBoolean>('/region/update', {
    method: 'POST',
    headers: {
      'Content-Type': 'application/json',
    },
    data: body,
    ...(options || {}),
  });
}
