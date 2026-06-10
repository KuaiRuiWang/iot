// @ts-ignore
/* eslint-disable */
import { request } from '@umijs/max';

/** 创建帖子 用户创建新帖子 POST /post/add */
export async function addPost(body: API.PostAddRequest, options?: { [key: string]: any }) {
  return request<API.BaseResponseLong>('/post/add', {
    method: 'POST',
    headers: {
      'Content-Type': 'application/json',
    },
    data: body,
    ...(options || {}),
  });
}

/** 删除帖子 删除指定帖子（仅本人或管理员可删除） POST /post/delete */
export async function deletePost(body: API.DeleteRequest, options?: { [key: string]: any }) {
  return request<API.BaseResponseBoolean>('/post/delete', {
    method: 'POST',
    headers: {
      'Content-Type': 'application/json',
    },
    data: body,
    ...(options || {}),
  });
}

/** 编辑帖子 用户编辑自己的帖子 POST /post/edit */
export async function editPost(body: API.PostEditRequest, options?: { [key: string]: any }) {
  return request<API.BaseResponseBoolean>('/post/edit', {
    method: 'POST',
    headers: {
      'Content-Type': 'application/json',
    },
    data: body,
    ...(options || {}),
  });
}

/** 根据ID获取帖子 根据ID获取帖子详细信息 GET /post/get/vo */
export async function getPostVoById(
  // 叠加生成的Param类型 (非body参数swagger默认没有生成对象)
  params: API.getPostVOByIdParams,
  options?: { [key: string]: any },
) {
  return request<API.BaseResponsePostVO>('/post/get/vo', {
    method: 'GET',
    params: {
      ...params,
    },
    ...(options || {}),
  });
}

/** 分页获取帖子列表 管理员分页获取帖子列表 POST /post/list/page */
export async function listPostByPage(body: API.PostQueryRequest, options?: { [key: string]: any }) {
  return request<API.BaseResponsePagePost>('/post/list/page', {
    method: 'POST',
    headers: {
      'Content-Type': 'application/json',
    },
    data: body,
    ...(options || {}),
  });
}

/** 分页获取帖子脱敏列表 分页获取帖子脱敏信息列表 POST /post/list/page/vo */
export async function listPostVoByPage(
  body: API.PostQueryRequest,
  options?: { [key: string]: any },
) {
  return request<API.BaseResponsePagePostVO>('/post/list/page/vo', {
    method: 'POST',
    headers: {
      'Content-Type': 'application/json',
    },
    data: body,
    ...(options || {}),
  });
}

/** 分页获取我的帖子 分页获取当前用户的帖子列表 POST /post/my/list/page/vo */
export async function listMyPostVoByPage(
  body: API.PostQueryRequest,
  options?: { [key: string]: any },
) {
  return request<API.BaseResponsePagePostVO>('/post/my/list/page/vo', {
    method: 'POST',
    headers: {
      'Content-Type': 'application/json',
    },
    data: body,
    ...(options || {}),
  });
}

/** 搜索帖子 根据关键词搜索帖子 POST /post/search/page/vo */
export async function searchPostVoByPage(
  body: API.PostQueryRequest,
  options?: { [key: string]: any },
) {
  return request<API.BaseResponsePagePostVO>('/post/search/page/vo', {
    method: 'POST',
    headers: {
      'Content-Type': 'application/json',
    },
    data: body,
    ...(options || {}),
  });
}

/** 更新帖子 管理员更新帖子信息 POST /post/update */
export async function updatePost(body: API.PostUpdateRequest, options?: { [key: string]: any }) {
  return request<API.BaseResponseBoolean>('/post/update', {
    method: 'POST',
    headers: {
      'Content-Type': 'application/json',
    },
    data: body,
    ...(options || {}),
  });
}
