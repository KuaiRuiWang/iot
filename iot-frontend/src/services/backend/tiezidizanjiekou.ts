// @ts-ignore
/* eslint-disable */
import { request } from '@umijs/max';

/** 点赞/取消点赞帖子 用户点赞或取消点赞帖子 POST /post_thumb/ */
export async function doThumb(body: API.PostThumbAddRequest, options?: { [key: string]: any }) {
  return request<API.BaseResponseInteger>('/post_thumb/', {
    method: 'POST',
    headers: {
      'Content-Type': 'application/json',
    },
    data: body,
    ...(options || {}),
  });
}
