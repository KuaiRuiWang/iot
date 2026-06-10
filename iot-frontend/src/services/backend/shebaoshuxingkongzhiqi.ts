// @ts-ignore
/* eslint-disable */
import { request } from '@umijs/max';

/** 添加设备属性 添加设备属性 POST /attribute/add */
export async function addAttribute(
  body: API.AttributeAddRequest,
  options?: { [key: string]: any },
) {
  return request<API.BaseResponseBoolean>('/attribute/add', {
    method: 'POST',
    headers: {
      'Content-Type': 'application/json',
    },
    data: body,
    ...(options || {}),
  });
}

/** 获取数据类型名称列表 获取数据类型名称列表 GET /attribute/dataTypeNames */
export async function getAttributeDataTypeNames(options?: { [key: string]: any }) {
  return request<API.BaseResponseListString>('/attribute/dataTypeNames', {
    method: 'GET',
    ...(options || {}),
  });
}

/** 删除设备属性 删除设备属性 POST /attribute/delete/${param0} */
export async function deleteAttribute(
  // 叠加生成的Param类型 (非body参数swagger默认没有生成对象)
  params: API.deleteAttributeParams,
  options?: { [key: string]: any },
) {
  const { id: param0, ...queryParams } = params;
  return request<API.BaseResponseBoolean>(`/attribute/delete/${param0}`, {
    method: 'POST',
    params: { ...queryParams },
    ...(options || {}),
  });
}

/** 获取设备属性规则 获取设备属性规则 GET /attribute/get/attribute/rule/${param0} */
export async function getAttributeRule(
  // 叠加生成的Param类型 (非body参数swagger默认没有生成对象)
  params: API.getAttributeRuleParams,
  options?: { [key: string]: any },
) {
  const { attributeId: param0, ...queryParams } = params;
  return request<API.BaseResponseListAttributeRuleVO>(`/attribute/get/attribute/rule/${param0}`, {
    method: 'GET',
    params: { ...queryParams },
    ...(options || {}),
  });
}

/** 获取属性列表 获取属性列表 GET /attribute/list */
export async function attributeList(options?: { [key: string]: any }) {
  return request<API.BaseResponseListAttribute>('/attribute/list', {
    method: 'GET',
    ...(options || {}),
  });
}

/** 获取设备属性列表 获取设备属性列表 GET /attribute/listByIds/${param0} */
export async function getAttributeListByIds(
  // 叠加生成的Param类型 (非body参数swagger默认没有生成对象)
  params: API.getAttributeListByIdsParams,
  options?: { [key: string]: any },
) {
  const { ids: param0, ...queryParams } = params;
  return request<API.BaseResponseListAttribute>(`/attribute/listByIds/${param0}`, {
    method: 'GET',
    params: { ...queryParams },
    ...(options || {}),
  });
}

/** 更新设备属性 更新设备属性 POST /attribute/update */
export async function updateAttribute(body: API.Attribute, options?: { [key: string]: any }) {
  return request<API.BaseResponseBoolean>('/attribute/update', {
    method: 'POST',
    headers: {
      'Content-Type': 'application/json',
    },
    data: body,
    ...(options || {}),
  });
}
