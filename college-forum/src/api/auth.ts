import type {ResData} from "@/types/http";
import {disconnectChatSocket} from "@/utils/chatSocket";
import http, {clearToken, setToken} from "@/utils/http";

export interface LoginParams {
  username: string;
  password: string;
  code?: string;
  uuid?: string;
}

export interface TokenInfo {
  tokenName: string;
  tokenValue: string;
  isLogin: boolean;
  loginId: string;
}

export const loginApi = (data: LoginParams) => {
  return http.post<ResData<TokenInfo>>("/app/auth/login", data);
};

export const logoutApi = async () => {
  try {
    await http.get<ResData<boolean>>("/app/auth/logout");
  } finally {
    disconnectChatSocket();
    clearToken();
  }
};

export const persistToken = (tokenInfo: TokenInfo) => {
  if (tokenInfo?.tokenValue) {
    setToken(tokenInfo.tokenValue);
  }
};
