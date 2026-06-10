// @ts-ignore
/* eslint-disable */
import { request } from '@umijs/max';

/** 收藏/取消收藏帖子 用户收藏或取消收藏帖子 POST /post_favour/ */
export async function doPostFavour(
  body: API.PostFavourAddRequest,
  options?: { [key: string]: any },
) {
  return request<API.BaseResponseInteger>('/post_favour/', {
    method: 'POST',
    headers: {
      'Content-Type': 'application/json',
    },
    data: body,
    ...(options || {}),
  });
}

/** 获取帖子收藏用户列表 分页获取收藏指定帖子的用户列表 POST /post_favour/list/page */
export async function listFavourPostByPage(
  body: API.PostFavourQueryRequest,
  options?: { [key: string]: any },
) {
  return request<API.BaseResponsePagePostVO>('/post_favour/list/page', {
    method: 'POST',
    headers: {
      'Content-Type': 'application/json',
    },
    data: body,
    ...(options || {}),
  });
}

/** 获取我收藏的帖子列表 分页获取当前用户收藏的帖子列表 POST /post_favour/my/list/page */
export async function listMyFavourPostByPage(
  body: API.PostQueryRequest,
  options?: { [key: string]: any },
) {
  return request<API.BaseResponsePagePostVO>('/post_favour/my/list/page', {
    method: 'POST',
    headers: {
      'Content-Type': 'application/json',
    },
    data: body,
    ...(options || {}),
  });
}
