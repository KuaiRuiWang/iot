// @ts-ignore
/* eslint-disable */
import { request } from '@umijs/max';

/** 微信服务器验证 微信公众号服务器验证接口 GET / */
export async function check(
  // 叠加生成的Param类型 (非body参数swagger默认没有生成对象)
  params: API.checkParams,
  options?: { [key: string]: any },
) {
  return request<string>('/', {
    method: 'GET',
    params: {
      ...params,
    },
    ...(options || {}),
  });
}

/** 接收微信消息 接收并处理微信公众号消息 POST / */
export async function receiveMessage(options?: { [key: string]: any }) {
  return request<any>('/', {
    method: 'POST',
    ...(options || {}),
  });
}

/** 设置微信菜单 设置微信公众号自定义菜单 GET /setMenu */
export async function setMenu(options?: { [key: string]: any }) {
  return request<string>('/setMenu', {
    method: 'GET',
    ...(options || {}),
  });
}
