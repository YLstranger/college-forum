import type {HttpRequestConfig, HttpResponse} from "luch-request";
import Request from "luch-request";
import type {ResData} from "@/types/http";
import {redirectToLogin} from "@/utils/auth";

const TOKEN_KEY = "forum_token";
const TENANT_KEY = "forum_tenant_id";
const DEFAULT_TENANT_ID = "1";
const UNAUTHORIZED_CODES = new Set([401, 1401]);

export const getToken = () => uni.getStorageSync(TOKEN_KEY) as string;
export const setToken = (token: string) => uni.setStorageSync(TOKEN_KEY, token);
export const clearToken = () => uni.removeStorageSync(TOKEN_KEY);

export const getTenantId = () => {
  const value = uni.getStorageSync(TENANT_KEY);
  return value ? String(value) : DEFAULT_TENANT_ID;
};

export const setTenantId = (tenantId: string) => uni.setStorageSync(TENANT_KEY, tenantId);
export const clearTenantId = () => uni.removeStorageSync(TENANT_KEY);

export const isUnauthorizedCode = (code?: number | string | null) => {
  return UNAUTHORIZED_CODES.has(Number(code || 0));
};

const http = new Request();

http.setConfig((config) => {
  config.baseURL = import.meta.env.VITE_API_BASE_URL || "http://127.0.0.1:10501";
  config.timeout = 10000;
  return config;
});

http.interceptors.request.use(
  (config: HttpRequestConfig) => {
    config.header = config.header || {};
    const token = getToken();
    const tenantId = getTenantId();

    if (token) {
      config.header.Authorization = `Bearer ${token}`;
    }
    config.header["tenant-id"] = tenantId;

    return config;
  },
  (config) => Promise.reject(config),
);

http.interceptors.response.use(
  (response: HttpResponse<ResData>) => {
    const res = response.data;

    if (!res) {
      uni.showToast({ title: "服务没有返回数据", icon: "none" });
      return Promise.reject(response);
    }

    if (res.code !== 200) {
      if (isUnauthorizedCode(res.code)) {
        redirectToLogin(res.msg || "登录已失效，请重新登录");
        return Promise.reject(res);
      }

      uni.showToast({
        title: res.msg || "请求失败",
        icon: "none",
      });

      return Promise.reject(res);
    }

    return response;
  },
  (error) => {
    const requestError = error as { statusCode?: number; response?: { statusCode?: number } };
    const statusCode = Number(requestError.statusCode || requestError.response?.statusCode || 0);
    if (isUnauthorizedCode(statusCode)) {
      redirectToLogin("登录已失效，请重新登录");
      return Promise.reject(error);
    }

    uni.showToast({
      title: "网络异常，请稍后重试",
      icon: "none",
    });
    return Promise.reject(error);
  },
);

export default http;
