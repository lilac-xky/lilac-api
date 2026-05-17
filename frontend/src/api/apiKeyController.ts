// @ts-ignore
/* eslint-disable */
import request from "@/request";

/** 删除密钥 POST /api/user/apiKey/delete */
export async function deleteApiKey(
  body: API.DeleteRequest,
  options?: { [key: string]: any }
) {
  return request<API.ResultBoolean>("/api/user/apiKey/delete", {
    method: "POST",
    headers: {
      "Content-Type": "application/json",
    },
    data: body,
    ...(options || {}),
  });
}

/** 生成密钥 POST /api/user/apiKey/generate */
export async function generateApiKey(options?: { [key: string]: any }) {
  return request<API.ResultApiKeyVO>("/api/user/apiKey/generate", {
    method: "POST",
    ...(options || {}),
  });
}

/** 当前用户密钥列表 POST /api/user/apiKey/list */
export async function listApiKeys(options?: { [key: string]: any }) {
  return request<API.ResultListApiKeyVO>("/api/user/apiKey/list", {
    method: "POST",
    ...(options || {}),
  });
}
