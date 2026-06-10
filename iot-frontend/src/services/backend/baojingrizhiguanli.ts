// @ts-ignore
/* eslint-disable */
import { request } from '@umijs/max';

/** 删除报警日志 根据ID删除报警日志 POST /alarmLog/delete */
export async function deleteAlarmLog(body: API.DeleteRequest, options?: { [key: string]: any }) {
  return request<API.BaseResponseBoolean>('/alarmLog/delete', {
    method: 'POST',
    headers: {
      'Content-Type': 'application/json',
    },
    data: body,
    ...(options || {}),
  });
}

/** 批量删除报警日志 根据ID列表批量删除报警日志 POST /alarmLog/delete/batch */
export async function batchDeleteAlarmLog(body: number[], options?: { [key: string]: any }) {
  return request<API.BaseResponseBoolean>('/alarmLog/delete/batch', {
    method: 'POST',
    headers: {
      'Content-Type': 'application/json',
    },
    data: body,
    ...(options || {}),
  });
}

/** 根据ID获取报警日志 根据ID获取报警日志详细信息 GET /alarmLog/get */
export async function getAlarmLogById(
  // 叠加生成的Param类型 (非body参数swagger默认没有生成对象)
  params: API.getAlarmLogByIdParams,
  options?: { [key: string]: any },
) {
  return request<API.BaseResponseAlarmLog>('/alarmLog/get', {
    method: 'GET',
    params: {
      ...params,
    },
    ...(options || {}),
  });
}

/** 查询所有报警日志 根据条件查询所有报警日志 POST /alarmLog/list/all */
export async function listAllAlarmLogs(
  body: API.AlarmLogQueryRequest,
  options?: { [key: string]: any },
) {
  return request<API.BaseResponseListAlarmLog>('/alarmLog/list/all', {
    method: 'POST',
    headers: {
      'Content-Type': 'application/json',
    },
    data: body,
    ...(options || {}),
  });
}

/** 分页查询报警日志 根据条件分页查询报警日志列表 POST /alarmLog/list/page */
export async function listAlarmLogByPage(
  body: API.AlarmLogQueryRequest,
  options?: { [key: string]: any },
) {
  return request<API.BaseResponsePageAlarmLog>('/alarmLog/list/page', {
    method: 'POST',
    headers: {
      'Content-Type': 'application/json',
    },
    data: body,
    ...(options || {}),
  });
}
