// @ts-ignore
/* eslint-disable */
import request from "@/request";

/** 创建 POST /api/interfaceInfo/add */
export async function addInterfaceInfo(
  body: API.InterfaceInfoAddRequest,
  options?: { [key: string]: any }
) {
  return request<API.ResultLong>("/api/interfaceInfo/add", {
    method: "POST",
    headers: {
      "Content-Type": "application/json",
    },
    data: body,
    ...(options || {}),
  });
}

/** 删除 POST /api/interfaceInfo/delete */
export async function deleteInterfaceInfo(
  body: API.DeleteRequest,
  options?: { [key: string]: any }
) {
  return request<API.ResultBoolean>("/api/interfaceInfo/delete", {
    method: "POST",
    headers: {
      "Content-Type": "application/json",
    },
    data: body,
    ...(options || {}),
  });
}

/** 根据 id 获取 GET /api/interfaceInfo/get */
export async function getInterfaceInfoById(
  // 叠加生成的Param类型 (非body参数swagger默认没有生成对象)
  params: API.getInterfaceInfoByIdParams,
  options?: { [key: string]: any }
) {
  return request<API.ResultInterfaceInfo>("/api/interfaceInfo/get", {
    method: "GET",
    params: {
      ...params,
    },
    ...(options || {}),
  });
}

/** 测试调用接口 POST /api/interfaceInfo/invoke */
export async function invokeInterface(
  body: API.InvokeInterfaceRequest,
  options?: { [key: string]: any }
) {
  return request<API.ResultObject>("/api/interfaceInfo/invoke", {
    method: "POST",
    headers: {
      "Content-Type": "application/json",
    },
    data: body,
    ...(options || {}),
  });
}

/** 获取列表（仅管理员可使用） GET /api/interfaceInfo/list */
export async function listInterfaceInfo(
  // 叠加生成的Param类型 (非body参数swagger默认没有生成对象)
  params: API.listInterfaceInfoParams,
  options?: { [key: string]: any }
) {
  return request<API.ResultListInterfaceInfo>("/api/interfaceInfo/list", {
    method: "GET",
    params: {
      // current has a default value: 1
      current: "1",
      // pageSize has a default value: 10
      pageSize: "10",
      // sortOrder has a default value: descend
      sortOrder: "descend",

      ...params,
    },
    ...(options || {}),
  });
}

/** 分页获取列表 GET /api/interfaceInfo/list/page */
export async function listInterfaceInfoByPage(
  // 叠加生成的Param类型 (非body参数swagger默认没有生成对象)
  params: API.listInterfaceInfoByPageParams,
  options?: { [key: string]: any }
) {
  return request<API.ResultPageInterfaceInfo>("/api/interfaceInfo/list/page", {
    method: "GET",
    params: {
      // current has a default value: 1
      current: "1",
      // pageSize has a default value: 10
      pageSize: "10",
      // sortOrder has a default value: descend
      sortOrder: "descend",

      ...params,
    },
    ...(options || {}),
  });
}

/** 根据 id 获取接口市场详情 GET /api/interfaceInfo/market/get */
export async function getMarketDetail(
  // 叠加生成的Param类型 (非body参数swagger默认没有生成对象)
  params: API.getMarketDetailParams,
  options?: { [key: string]: any }
) {
  return request<API.ResultInterfaceMarketVO>("/api/interfaceInfo/market/get", {
    method: "GET",
    params: {
      ...params,
    },
    ...(options || {}),
  });
}

/** 接口市场分页列表 POST /api/interfaceInfo/marketList */
export async function marketList(
  body: API.InterfaceInfoQueryRequest,
  options?: { [key: string]: any }
) {
  return request<API.ResultPageInterfaceMarketVO>(
    "/api/interfaceInfo/marketList",
    {
      method: "POST",
      headers: {
        "Content-Type": "application/json",
      },
      data: body,
      ...(options || {}),
    }
  );
}

/** 下线接口 POST /api/interfaceInfo/offline */
export async function offlineInterfaceInfo(
  body: API.IdRequest,
  options?: { [key: string]: any }
) {
  return request<API.ResultBoolean>("/api/interfaceInfo/offline", {
    method: "POST",
    headers: {
      "Content-Type": "application/json",
    },
    data: body,
    ...(options || {}),
  });
}

/** 上线接口 POST /api/interfaceInfo/online */
export async function onlineInterfaceInfo(
  body: API.IdRequest,
  options?: { [key: string]: any }
) {
  return request<API.ResultBoolean>("/api/interfaceInfo/online", {
    method: "POST",
    headers: {
      "Content-Type": "application/json",
    },
    data: body,
    ...(options || {}),
  });
}

/** 更新 POST /api/interfaceInfo/update */
export async function updateInterfaceInfo(
  body: API.InterfaceInfoUpdateRequest,
  options?: { [key: string]: any }
) {
  return request<API.ResultBoolean>("/api/interfaceInfo/update", {
    method: "POST",
    headers: {
      "Content-Type": "application/json",
    },
    data: body,
    ...(options || {}),
  });
}
