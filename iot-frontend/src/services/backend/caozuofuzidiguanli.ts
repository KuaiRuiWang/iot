// @ts-ignore
/* eslint-disable */
import { request } from '@umijs/max';

/** 创建操作符字典 创建新的操作符字典条目 POST /operatorDict/add */
export async function addOperatorDict(
  body: API.OperatorDictAddRequest,
  options?: { [key: string]: any },
) {
  return request<API.BaseResponseLong>('/operatorDict/add', {
    method: 'POST',
    headers: {
      'Content-Type': 'application/json',
    },
    data: body,
    ...(options || {}),
  });
}

/** 删除操作符字典 根据ID删除操作符字典条目 POST /operatorDict/delete */
export async function deleteOperatorDict(
  body: API.DeleteRequest,
  options?: { [key: string]: any },
) {
  return request<API.BaseResponseBoolean>('/operatorDict/delete', {
    method: 'POST',
    headers: {
      'Content-Type': 'application/json',
    },
    data: body,
    ...(options || {}),
  });
}

/** 获取操作符字典 根据ID获取操作符字典详情 GET /operatorDict/get */
export async function getOperatorDictById(
  // 叠加生成的Param类型 (非body参数swagger默认没有生成对象)
  params: API.getOperatorDictByIdParams,
  options?: { [key: string]: any },
) {
  return request<API.BaseResponseOperatorDict>('/operatorDict/get', {
    method: 'GET',
    params: {
      ...params,
    },
    ...(options || {}),
  });
}

/** 获取所有操作符字典 获取所有操作符字典列表，不分页 GET /operatorDict/list */
export async function listOperatorDict(options?: { [key: string]: any }) {
  return request<API.BaseResponseListOperatorDict>('/operatorDict/list', {
    method: 'GET',
    ...(options || {}),
  });
}

/** 分页查询操作符字典 分页获取操作符字典列表，支持多条件查询 POST /operatorDict/list/page */
export async function listOperatorDictByPage(
  body: API.OperatorDictQueryRequest,
  options?: { [key: string]: any },
) {
  return request<API.BaseResponsePageOperatorDict>('/operatorDict/list/page', {
    method: 'POST',
    headers: {
      'Content-Type': 'application/json',
    },
    data: body,
    ...(options || {}),
  });
}

/** 更新操作符字典 更新操作符字典条目信息 POST /operatorDict/update */
export async function updateOperatorDict(
  body: API.OperatorDictUpdateRequest,
  options?: { [key: string]: any },
) {
  return request<API.BaseResponseBoolean>('/operatorDict/update', {
    method: 'POST',
    headers: {
      'Content-Type': 'application/json',
    },
    data: body,
    ...(options || {}),
  });
}
