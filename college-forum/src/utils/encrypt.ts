import JSEncrypt from "@/utils/vendor/jsencrypt";

const PUBLIC_KEY_HEADER = "-----BEGIN PUBLIC KEY-----";
const PUBLIC_KEY_FOOTER = "-----END PUBLIC KEY-----";
const PLACEHOLDER_PUBLIC_KEY = "your_rsa_public_key";

const normalizePublicKey = (rawKey: string) => {
  const key = rawKey.trim();
  if (!key || key === PLACEHOLDER_PUBLIC_KEY) {
    return "";
  }

  if (key.includes(PUBLIC_KEY_HEADER)) {
    return key;
  }

  const body = key.replace(/\s+/g, "");
  const wrapped = body.match(/.{1,64}/g)?.join("\n") || body;
  return `${PUBLIC_KEY_HEADER}\n${wrapped}\n${PUBLIC_KEY_FOOTER}`;
};

export const encryptLoginPassword = (password: string) => {
  const publicKey = normalizePublicKey(import.meta.env.VITE_LOGIN_RSA_PUBLIC_KEY || "");
  if (!publicKey) {
    return "";
  }

  const encryptor = new JSEncrypt();
  encryptor.setPublicKey(publicKey);
  return encryptor.encrypt(password) || "";
};
