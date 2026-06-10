// @ts-ignore
/* eslint-disable */
import { request } from '@umijs/max';

/** 发布MQTT消息 向指定主题发布MQTT消息 POST /mqtt/publish */
export async function publish(
  // 叠加生成的Param类型 (非body参数swagger默认没有生成对象)
  params: API.publishParams,
  options?: { [key: string]: any },
) {
  return request<API.BaseResponseString>('/mqtt/publish', {
    method: 'POST',
    params: {
      ...params,
    },
    ...(options || {}),
  });
}

/** 高级发布MQTT消息 向指定主题发布MQTT消息，支持QoS和保留标志设置 POST /mqtt/publish/advanced */
export async function publishAdvanced(
  // 叠加生成的Param类型 (非body参数swagger默认没有生成对象)
  params: API.publishAdvancedParams,
  options?: { [key: string]: any },
) {
  return request<API.BaseResponseString>('/mqtt/publish/advanced', {
    method: 'POST',
    params: {
      // qos has a default value: 1
      qos: '1',
      ...params,
    },
    ...(options || {}),
  });
}

/** 重新连接MQTT 重新连接MQTT服务器 POST /mqtt/reconnect */
export async function reconnect(options?: { [key: string]: any }) {
  return request<API.BaseResponseString>('/mqtt/reconnect', {
    method: 'POST',
    ...(options || {}),
  });
}

/** 获取MQTT连接状态 获取当前MQTT客户端的连接状态 GET /mqtt/status */
export async function getStatus(options?: { [key: string]: any }) {
  return request<API.BaseResponseString>('/mqtt/status', {
    method: 'GET',
    ...(options || {}),
  });
}

/** 订阅MQTT主题 订阅指定的MQTT主题 POST /mqtt/subscribe */
export async function subscribe(
  // 叠加生成的Param类型 (非body参数swagger默认没有生成对象)
  params: API.subscribeParams,
  options?: { [key: string]: any },
) {
  return request<API.BaseResponseString>('/mqtt/subscribe', {
    method: 'POST',
    params: {
      ...params,
    },
    ...(options || {}),
  });
}

/** 高级订阅MQTT主题 订阅指定的MQTT主题，支持QoS设置 POST /mqtt/subscribe/advanced */
export async function subscribeAdvanced(
  // 叠加生成的Param类型 (非body参数swagger默认没有生成对象)
  params: API.subscribeAdvancedParams,
  options?: { [key: string]: any },
) {
  return request<API.BaseResponseString>('/mqtt/subscribe/advanced', {
    method: 'POST',
    params: {
      // qos has a default value: 1
      qos: '1',
      ...params,
    },
    ...(options || {}),
  });
}

/** 获取订阅列表 获取当前已订阅的MQTT主题列表 GET /mqtt/subscriptions */
export async function getSubscriptions(options?: { [key: string]: any }) {
  return request<API.BaseResponseMapStringObject>('/mqtt/subscriptions', {
    method: 'GET',
    ...(options || {}),
  });
}

/** 取消订阅MQTT主题 取消订阅指定的MQTT主题 POST /mqtt/unsubscribe */
export async function unsubscribe(
  // 叠加生成的Param类型 (非body参数swagger默认没有生成对象)
  params: API.unsubscribeParams,
  options?: { [key: string]: any },
) {
  return request<API.BaseResponseString>('/mqtt/unsubscribe', {
    method: 'POST',
    params: {
      ...params,
    },
    ...(options || {}),
  });
}
