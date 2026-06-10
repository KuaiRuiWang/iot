// @ts-ignore
/* eslint-disable */
import { request } from '@umijs/max';

/** 图片标注ByApi 图片标注ByApi POST /imageEdit/imagEditByApi */
export async function imagEditByApi(body: API.Base64PostRequest, options?: { [key: string]: any }) {
  return request<API.BaseResponseString>('/imageEdit/imagEditByApi', {
    method: 'POST',
    headers: {
      'Content-Type': 'application/json',
    },
    data: body,
    ...(options || {}),
  });
}

/** 图片标注ByApiById 图片标注ByApiById GET /imageEdit/imagEditByApiById */
export async function imagEditByApiById(
  // 叠加生成的Param类型 (非body参数swagger默认没有生成对象)
  params: API.imagEditByApiByIdParams,
  options?: { [key: string]: any },
) {
  return request<API.BaseResponseString>('/imageEdit/imagEditByApiById', {
    method: 'GET',
    params: {
      ...params,
    },
    ...(options || {}),
  });
}

/** 图片标注ByQwenVl 图片标注ByQwenVl GET /imageEdit/imagEditByQwenVl */
export async function imagEditByGwenVl(
  // 叠加生成的Param类型 (非body参数swagger默认没有生成对象)
  params: API.imagEditByGwenVlParams,
  options?: { [key: string]: any },
) {
  return request<API.BaseResponseString>('/imageEdit/imagEditByQwenVl', {
    method: 'GET',
    params: {
      ...params,
    },
    ...(options || {}),
  });
}

/** 分页查询图片标注 根据条件分页查询图片标注列表 POST /imageEdit/list/page */
export async function getImageEditListByPage(
  body: API.ImageEditQueryRequest,
  options?: { [key: string]: any },
) {
  return request<API.BaseResponsePageImageEdit>('/imageEdit/list/page', {
    method: 'POST',
    headers: {
      'Content-Type': 'application/json',
    },
    data: body,
    ...(options || {}),
  });
}
