// @ts-ignore
/* eslint-disable */
import { request } from '@umijs/max';

/** 图片ByBase64 图片ByBase64 POST /ai/imageByBase64 */
export async function imageByBase64(body: API.Base64Request, options?: { [key: string]: any }) {
  return request<string>('/ai/imageByBase64', {
    method: 'POST',
    headers: {
      'Content-Type': 'application/json',
    },
    data: body,
    ...(options || {}),
  });
}

/** 图片编辑 图片编辑 GET /ai/imageEdit/${param0} */
export async function imageEdit(
  // 叠加生成的Param类型 (非body参数swagger默认没有生成对象)
  params: API.imageEditParams,
  options?: { [key: string]: any },
) {
  const { id: param0, ...queryParams } = params;
  return request<string>(`/ai/imageEdit/${param0}`, {
    method: 'GET',
    params: { ...queryParams },
    ...(options || {}),
  });
}

/** 图片编辑ByBase64 图片编辑ByBase64 POST /ai/imageEditByBase64 */
export async function imageEditByBase64(body: API.Base64Request, options?: { [key: string]: any }) {
  return request<string>('/ai/imageEditByBase64', {
    method: 'POST',
    headers: {
      'Content-Type': 'application/json',
    },
    data: body,
    ...(options || {}),
  });
}

/** 图片编辑ByGPT 图片编辑ByGPT POST /ai/imageEditByGPT */
export async function imageEditByGpt(
  body: API.Base64PostRequest,
  options?: { [key: string]: any },
) {
  return request<string>('/ai/imageEditByGPT', {
    method: 'POST',
    headers: {
      'Content-Type': 'application/json',
    },
    data: body,
    ...(options || {}),
  });
}
