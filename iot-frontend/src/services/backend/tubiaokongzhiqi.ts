// @ts-ignore
/* eslint-disable */
import { request } from '@umijs/max';

/** 为Echarts表格获取设备运行数据历史 为Echarts表格获取设备运行数据历史 GET /echarts/getDeviceRuntimeDataHistory/${param0} */
export async function getDeviceRuntimeDataHistoryToEcharts(
  // 叠加生成的Param类型 (非body参数swagger默认没有生成对象)
  params: API.getDeviceRuntimeDataHistoryToEchartsParams,
  options?: { [key: string]: any },
) {
  const { deviceId: param0, ...queryParams } = params;
  return request<API.BaseResponseListDeviceRunTimeDateHistoryVO>(
    `/echarts/getDeviceRuntimeDataHistory/${param0}`,
    {
      method: 'GET',
      params: { ...queryParams },
      ...(options || {}),
    },
  );
}

/** 为Echarts表格获取设备运行数据 为Echarts表格获取设备运行数据 GET /echarts/getDeviceRuntimeDataToEcharts/${param0} */
export async function getDeviceRuntimeDataToEcharts(
  // 叠加生成的Param类型 (非body参数swagger默认没有生成对象)
  params: API.getDeviceRuntimeDataToEchartsParams,
  options?: { [key: string]: any },
) {
  const { deviceId: param0, ...queryParams } = params;
  return request<API.BaseResponseListDeviceRunTimeDateVO>(
    `/echarts/getDeviceRuntimeDataToEcharts/${param0}`,
    {
      method: 'GET',
      params: { ...queryParams },
      ...(options || {}),
    },
  );
}

/** 获取在线设备 获取在线设备 GET /echarts/getOnlineDevice */
export async function getOnlineDevice(options?: { [key: string]: any }) {
  return request<API.BaseResponseListOnlineDeviceInfo>('/echarts/getOnlineDevice', {
    method: 'GET',
    ...(options || {}),
  });
}
