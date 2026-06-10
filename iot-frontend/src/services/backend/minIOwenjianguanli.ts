// @ts-ignore
/* eslint-disable */
import { request } from '@umijs/max';

/** 创建存储桶 创建新的存储桶 POST /minio/bucket/create */
export async function createBucket(
  // 叠加生成的Param类型 (非body参数swagger默认没有生成对象)
  params: API.createBucketParams,
  options?: { [key: string]: any },
) {
  return request<API.BaseResponseString>('/minio/bucket/create', {
    method: 'POST',
    params: {
      ...params,
    },
    ...(options || {}),
  });
}

/** 检查存储桶 检查存储桶是否存在 GET /minio/bucket/exists */
export async function bucketExists(
  // 叠加生成的Param类型 (非body参数swagger默认没有生成对象)
  params: API.bucketExistsParams,
  options?: { [key: string]: any },
) {
  return request<API.BaseResponseMapStringObject>('/minio/bucket/exists', {
    method: 'GET',
    params: {
      ...params,
    },
    ...(options || {}),
  });
}

/** 获取存储桶统计 获取存储桶的使用情况统计 GET /minio/bucket/stats */
export async function getBucketStats(
  // 叠加生成的Param类型 (非body参数swagger默认没有生成对象)
  params: API.getBucketStatsParams,
  options?: { [key: string]: any },
) {
  return request<API.BaseResponseMapStringObject>('/minio/bucket/stats', {
    method: 'GET',
    params: {
      ...params,
    },
    ...(options || {}),
  });
}

/** 列出所有存储桶 获取所有存储桶的列表 GET /minio/buckets */
export async function listBuckets(options?: { [key: string]: any }) {
  return request<API.BaseResponseListMapStringObject>('/minio/buckets', {
    method: 'GET',
    ...(options || {}),
  });
}

/** 删除文件 从MinIO删除文件 DELETE /minio/delete */
export async function deleteFile(
  // 叠加生成的Param类型 (非body参数swagger默认没有生成对象)
  params: API.deleteFileParams,
  options?: { [key: string]: any },
) {
  return request<API.BaseResponseString>('/minio/delete', {
    method: 'DELETE',
    params: {
      ...params,
    },
    ...(options || {}),
  });
}

/** 文件下载 从MinIO下载文件 GET /minio/download */
export async function downloadFile(
  // 叠加生成的Param类型 (非body参数swagger默认没有生成对象)
  params: API.downloadFileParams,
  options?: { [key: string]: any },
) {
  return request<string>('/minio/download', {
    method: 'GET',
    params: {
      ...params,
    },
    ...(options || {}),
  });
}

/** 复制对象 将对象从一个位置复制到另一个位置 POST /minio/object/copy */
export async function copyObject(
  // 叠加生成的Param类型 (非body参数swagger默认没有生成对象)
  params: API.copyObjectParams,
  options?: { [key: string]: any },
) {
  return request<API.BaseResponseString>('/minio/object/copy', {
    method: 'POST',
    params: {
      ...params,
    },
    ...(options || {}),
  });
}

/** 检查对象存在 检查指定对象是否存在 GET /minio/object/exists */
export async function objectExists(
  // 叠加生成的Param类型 (非body参数swagger默认没有生成对象)
  params: API.objectExistsParams,
  options?: { [key: string]: any },
) {
  return request<API.BaseResponseMapStringObject>('/minio/object/exists', {
    method: 'GET',
    params: {
      ...params,
    },
    ...(options || {}),
  });
}

/** 获取对象信息 获取指定对象的详细信息 GET /minio/object/info */
export async function getObjectInfo(
  // 叠加生成的Param类型 (非body参数swagger默认没有生成对象)
  params: API.getObjectInfoParams,
  options?: { [key: string]: any },
) {
  return request<API.BaseResponseMapStringObject>('/minio/object/info', {
    method: 'GET',
    params: {
      ...params,
    },
    ...(options || {}),
  });
}

/** 列出存储桶对象 列出指定存储桶中的所有对象 GET /minio/objects */
export async function listObjects(
  // 叠加生成的Param类型 (非body参数swagger默认没有生成对象)
  params: API.listObjectsParams,
  options?: { [key: string]: any },
) {
  return request<API.BaseResponseListMapStringObject>('/minio/objects', {
    method: 'GET',
    params: {
      // recursive has a default value: true
      recursive: 'true',
      ...params,
    },
    ...(options || {}),
  });
}

/** 批量删除对象 批量删除指定的对象 DELETE /minio/objects/batch */
export async function deleteObjects(
  // 叠加生成的Param类型 (非body参数swagger默认没有生成对象)
  params: API.deleteObjectsParams,
  body: string[],
  options?: { [key: string]: any },
) {
  return request<API.BaseResponseMapStringObject>('/minio/objects/batch', {
    method: 'DELETE',
    headers: {
      'Content-Type': 'application/json',
    },
    params: {
      ...params,
    },
    data: body,
    ...(options || {}),
  });
}

/** 获取临时文件URL 获取文件的临时访问URL GET /minio/temp-url */
export async function getTempFileUrl(
  // 叠加生成的Param类型 (非body参数swagger默认没有生成对象)
  params: API.getTempFileUrlParams,
  options?: { [key: string]: any },
) {
  return request<API.BaseResponseMapStringString>('/minio/temp-url', {
    method: 'GET',
    params: {
      // expires has a default value: 3600
      expires: '3600',
      ...params,
    },
    ...(options || {}),
  });
}

/** 文件上传 上传文件到MinIO存储 POST /minio/upload */
export async function uploadFile(
  // 叠加生成的Param类型 (非body参数swagger默认没有生成对象)
  params: API.uploadFileParams,
  body: {},
  options?: { [key: string]: any },
) {
  return request<API.BaseResponseMapStringString>('/minio/upload', {
    method: 'POST',
    headers: {
      'Content-Type': 'application/json',
    },
    params: {
      // bucketName has a default value: default
      bucketName: 'default',
      ...params,
    },
    data: body,
    ...(options || {}),
  });
}

/** 获取文件URL 获取文件的访问URL GET /minio/url */
export async function getFileUrl(
  // 叠加生成的Param类型 (非body参数swagger默认没有生成对象)
  params: API.getFileUrlParams,
  options?: { [key: string]: any },
) {
  return request<API.BaseResponseMapStringString>('/minio/url', {
    method: 'GET',
    params: {
      ...params,
    },
    ...(options || {}),
  });
}
