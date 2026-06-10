// @ts-ignore
/* eslint-disable */
import { request } from '@umijs/max';

/** 批量图片转Base64 批量将图片文件转换为Base64编码 POST /image/batch-to-base64 */
export async function batchImageToBase64(
  // 叠加生成的Param类型 (非body参数swagger默认没有生成对象)
  params: API.batchImageToBase64Params,
  options?: { [key: string]: any },
) {
  return request<API.BaseResponseMapStringObject>('/image/batch-to-base64', {
    method: 'POST',
    params: {
      ...params,
    },
    ...(options || {}),
  });
}

/** Base64转图片上传 将Base64编码字符串转换为图片文件并上传到MinIO，返回访问URL POST /image/from-base64/upload */
export async function base64ToImageUpload(
  body: API.Base64DownloadRequest,
  options?: { [key: string]: any },
) {
  return request<API.BaseResponseMapStringObject>('/image/from-base64/upload', {
    method: 'POST',
    headers: {
      'Content-Type': 'application/json',
    },
    data: body,
    ...(options || {}),
  });
}

/** 图片转Base64 将上传的图片文件转换为Base64编码字符串 POST /image/to-base64 */
export async function imageToBase64(body: {}, options?: { [key: string]: any }) {
  return request<API.BaseResponseMapStringObject>('/image/to-base64', {
    method: 'POST',
    headers: {
      'Content-Type': 'application/json',
    },
    data: body,
    ...(options || {}),
  });
}

/** Base64验证 验证Base64字符串是否为有效的图片数据并返回图片信息 POST /image/validate-base64 */
export async function validateBase64(
  body: API.Base64ValidateRequest,
  options?: { [key: string]: any },
) {
  return request<API.BaseResponseMapStringObject>('/image/validate-base64', {
    method: 'POST',
    headers: {
      'Content-Type': 'application/json',
    },
    data: body,
    ...(options || {}),
  });
}
