declare module "@/utils/vendor/jsencrypt" {
  export default class JSEncrypt {
    setPublicKey(publicKey: string): void;
    encrypt(content: string): string | false;
  }
}
