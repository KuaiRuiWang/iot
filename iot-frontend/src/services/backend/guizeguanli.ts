// @ts-ignore
/* eslint-disable */
import { request } from '@umijs/max';

/** 创建规则 创建新的规则 POST /rule/add */
export async function addRule(body: API.RuleAddRequest, options?: { [key: string]: any }) {
  return request<API.BaseResponseBoolean>('/rule/add', {
    method: 'POST',
    headers: {
      'Content-Type': 'application/json',
    },
    data: body,
    ...(options || {}),
  });
}

/** 删除规则 根据ID删除规则 DELETE /rule/delete/${param0} */
export async function deleteRule(
  // 叠加生成的Param类型 (非body参数swagger默认没有生成对象)
  params: API.deleteRuleParams,
  options?: { [key: string]: any },
) {
  const { id: param0, ...queryParams } = params;
  return request<API.BaseResponseBoolean>(`/rule/delete/${param0}`, {
    method: 'DELETE',
    params: { ...queryParams },
    ...(options || {}),
  });
}

/** 获取规则 根据ID获取规则详情 GET /rule/get/${param0} */
export async function getRuleById(
  // 叠加生成的Param类型 (非body参数swagger默认没有生成对象)
  params: API.getRuleByIdParams,
  options?: { [key: string]: any },
) {
  const { id: param0, ...queryParams } = params;
  return request<API.BaseResponseRuleVO>(`/rule/get/${param0}`, {
    method: 'GET',
    params: { ...queryParams },
    ...(options || {}),
  });
}

/** 获取所有规则 获取所有规则列表 GET /rule/list/all */
export async function listAllRules(options?: { [key: string]: any }) {
  return request<API.BaseResponseListRuleVO>('/rule/list/all', {
    method: 'GET',
    ...(options || {}),
  });
}

/** 分页查询规则 分页获取规则列表 POST /rule/list/page */
export async function listRuleByPage(body: API.RuleQueryRequest, options?: { [key: string]: any }) {
  return request<API.BaseResponsePageRuleVO>('/rule/list/page', {
    method: 'POST',
    headers: {
      'Content-Type': 'application/json',
    },
    data: body,
    ...(options || {}),
  });
}

/** 更新规则 更新规则信息 POST /rule/update */
export async function updateRule(body: API.RuleUpdateRequest, options?: { [key: string]: any }) {
  return request<API.BaseResponseBoolean>('/rule/update', {
    method: 'POST',
    headers: {
      'Content-Type': 'application/json',
    },
    data: body,
    ...(options || {}),
  });
}
