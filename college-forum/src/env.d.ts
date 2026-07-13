/// <reference types="vite/client" />

interface ImportMetaEnv {
  readonly VITE_API_BASE_URL: string;
  readonly VITE_LOGIN_RSA_PUBLIC_KEY: string;
  readonly VITE_CHAT_WS_URL: string;
}

interface ImportMeta {
  readonly env: ImportMetaEnv;
}
