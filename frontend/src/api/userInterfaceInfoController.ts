// @ts-ignore
/* eslint-disable */
import request from "@/request";

/** 新增（管理员） POST /api/userInterfaceInfo/add */
export async function addUserInterfaceInfo(
  body: API.UserInterfaceInfoAddRequest,
  options?: { [key: string]: any }
) {
  return request<API.ResultLong>("/api/userInterfaceInfo/add", {
    method: "POST",
    headers: { "Content-Type": "application/json" },
    data: body,
    ...(options || {}),
  });
}

/** 删除 POST /api/userInterfaceInfo/delete */
export async function deleteUserInterfaceInfo(
  body: API.DeleteRequest,
  options?: { [key: string]: any }
) {
  return request<API.ResultBoolean>("/api/userInterfaceInfo/delete", {
    method: "POST",
    headers: { "Content-Type": "application/json" },
    data: body,
    ...(options || {}),
  });
}

/** 更新 POST /api/userInterfaceInfo/update */
export async function updateUserInterfaceInfo(
  body: API.UserInterfaceInfoUpdateRequest,
  options?: { [key: string]: any }
) {
  return request<API.ResultBoolean>("/api/userInterfaceInfo/update", {
    method: "POST",
    headers: { "Content-Type": "application/json" },
    data: body,
    ...(options || {}),
  });
}

/** 根据 id 获取 GET /api/userInterfaceInfo/get */
export async function getUserInterfaceInfoById(
  params: { id: number },
  options?: { [key: string]: any }
) {
  return request<API.ResultUserInterfaceInfo>("/api/userInterfaceInfo/get", {
    method: "GET",
    params: { ...params },
    ...(options || {}),
  });
}

/** 联表分页（管理端） POST /api/userInterfaceInfo/list/page/vo */
export async function listUserInterfaceInfoVOByPage(
  body: API.UserInterfaceInfoQueryRequest,
  options?: { [key: string]: any }
) {
  return request<API.ResultPageUserInterfaceInfoVO>(
    "/api/userInterfaceInfo/list/page/vo",
    {
      method: "POST",
      headers: { "Content-Type": "application/json" },
      data: body,
      ...(options || {}),
    }
  );
}

/** 当前用户的调用情况列表 GET /api/userInterfaceInfo/my/list */
export async function listMyUserInterfaceInfo(options?: { [key: string]: any }) {
  return request<API.ResultListUserInterfaceInfoVO>(
    "/api/userInterfaceInfo/my/list",
    { method: "GET", ...(options || {}) }
  );
}
