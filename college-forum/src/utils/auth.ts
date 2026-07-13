import {disconnectChatSocket} from "@/utils/chatSocket";
import {clearTenantId, clearToken, getToken} from "@/utils/http";

export const LOGIN_PAGE = "/pages/login/index";
export const HOME_TAB = "/pages/home/index";
const LOGIN_ROUTE = "pages/login/index";
const PUBLIC_ROUTES = new Set([LOGIN_ROUTE]);
let redirecting = false;

export const hasLogin = () => Boolean(getToken());

export const isPublicRoute = (route?: string) => {
  return !route || PUBLIC_ROUTES.has(route);
};

export const clearAuthStorage = () => {
  disconnectChatSocket();
  clearToken();
  clearTenantId();
};

export const redirectToLogin = (message = "登录已失效，请重新登录") => {
  clearAuthStorage();
  const pages = getCurrentPages();
  const currentRoute = pages[pages.length - 1]?.route;
  if (currentRoute === LOGIN_ROUTE || redirecting) {
    return;
  }
  redirecting = true;
  uni.showToast({ title: message, icon: "none" });
  uni.reLaunch({ url: LOGIN_PAGE });
  setTimeout(() => {
    redirecting = false;
  }, 300);
};

export const ensureAuthorized = () => {
  if (!hasLogin()) {
    redirectToLogin("请先登录");
    return false;
  }
  return true;
};

const normalizeRoute = (url?: string) => {
  if (!url) return "";
  return url.replace(/^\//, "").split("?")[0];
};

const shouldBlockNavigation = (url?: string) => {
  const route = normalizeRoute(url);
  return Boolean(route) && !isPublicRoute(route) && !hasLogin();
};

const createNavigationGuard = () => {
  return {
    invoke(args: Record<string, unknown>) {
      const url = typeof args?.url === "string" ? args.url : "";
      if (!shouldBlockNavigation(url)) {
        return args;
      }
      redirectToLogin("请先登录");
      return false;
    },
  };
};

export const installRouteGuards = () => {
  uni.addInterceptor("navigateTo", createNavigationGuard());
  uni.addInterceptor("redirectTo", createNavigationGuard());
  uni.addInterceptor("reLaunch", createNavigationGuard());
  uni.addInterceptor("switchTab", createNavigationGuard());
};
