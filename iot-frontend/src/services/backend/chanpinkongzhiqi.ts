// @ts-ignore
/* eslint-disable */
import { request } from '@umijs/max';

/** 添加产品 添加产品 POST /product/add */
export async function addProduct(body: API.ProductAddRequest, options?: { [key: string]: any }) {
  return request<API.BaseResponseBoolean>('/product/add', {
    method: 'POST',
    headers: {
      'Content-Type': 'application/json',
    },
    data: body,
    ...(options || {}),
  });
}

/** 删除产品 删除产品 DELETE /product/delete/${param0} */
export async function deleteProduct(
  // 叠加生成的Param类型 (非body参数swagger默认没有生成对象)
  params: API.deleteProductParams,
  options?: { [key: string]: any },
) {
  const { id: param0, ...queryParams } = params;
  return request<API.BaseResponseBoolean>(`/product/delete/${param0}`, {
    method: 'DELETE',
    params: { ...queryParams },
    ...(options || {}),
  });
}

/** 获取产品列表 获取产品列表 GET /product/list */
export async function getProductList(options?: { [key: string]: any }) {
  return request<API.BaseResponseListProductListVO>('/product/list', {
    method: 'GET',
    ...(options || {}),
  });
}

/** 更新产品 更新产品 POST /product/update */
export async function updateProduct(
  body: API.ProductUpdateRequest,
  options?: { [key: string]: any },
) {
  return request<API.BaseResponseBoolean>('/product/update', {
    method: 'POST',
    headers: {
      'Content-Type': 'application/json',
    },
    data: body,
    ...(options || {}),
  });
}
