import type {ChatSocketEvent} from "@/api/chat";
import {getToken, isUnauthorizedCode} from "@/utils/http";

type ChatSocketListener = (event: ChatSocketEvent) => void;

const HEARTBEAT = "heartbeat";
const HEARTBEAT_CODE = 1000;
const HEARTBEAT_INTERVAL = 25000;
const RECONNECT_DELAY = 3000;
const CONNECT_TIMEOUT = 5000;
const DEFAULT_API_BASE_URL = "http://127.0.0.1:10501";

let socketTask: UniApp.SocketTask | null = null;
let heartbeatTimer: ReturnType<typeof setInterval> | null = null;
let reconnectTimer: ReturnType<typeof setTimeout> | null = null;
let connectTimeoutTimer: ReturnType<typeof setTimeout> | null = null;
let manuallyClosed = false;
let connected = false;
let connectPromise: Promise<boolean> | null = null;
let resolveConnectPromise: ((value: boolean) => void) | null = null;

const listeners = new Set<ChatSocketListener>();

const forceLogout = async (message = "登录已失效，请重新登录") => {
  const auth = await import("@/utils/auth");
  auth.redirectToLogin(message);
};

const clearHeartbeat = () => {
  if (heartbeatTimer) {
    clearInterval(heartbeatTimer);
    heartbeatTimer = null;
  }
};

const clearReconnect = () => {
  if (reconnectTimer) {
    clearTimeout(reconnectTimer);
    reconnectTimer = null;
  }
};

const clearConnectTimeout = () => {
  if (connectTimeoutTimer) {
    clearTimeout(connectTimeoutTimer);
    connectTimeoutTimer = null;
  }
};

const emit = (event: ChatSocketEvent) => {
  listeners.forEach((listener) => listener(event));
};

const toIdText = (value: unknown) => (value === undefined || value === null ? undefined : String(value));

const toWebSocketBaseUrl = (baseUrl: string) => {
  return baseUrl.replace(/^https:\/\//i, "wss://").replace(/^http:\/\//i, "ws://").replace(/\/+$/, "");
};

const normalizeChatEvent = (event?: ChatSocketEvent): ChatSocketEvent | undefined => {
  if (!event) {
    return event;
  }
  const normalized: ChatSocketEvent = {
    ...event,
    sessionId: toIdText(event.sessionId),
    readerId: toIdText(event.readerId),
    userId: toIdText(event.userId),
  };

  if (event.session) {
    normalized.session = {
      ...event.session,
      id: toIdText(event.session.id) || "",
      targetUserId: toIdText(event.session.targetUserId) || "",
      unreadCount: Number(event.session.unreadCount || 0),
    };
  }

  if (event.message) {
    normalized.message = {
      ...event.message,
      id: toIdText(event.message.id) || "",
      sessionId: toIdText(event.message.sessionId) || "",
      senderId: toIdText(event.message.senderId) || "",
      receiverId: toIdText(event.message.receiverId) || "",
      bizId: toIdText(event.message.bizId),
      sharedPost: event.message.sharedPost
        ? {
            ...event.message.sharedPost,
            postId: toIdText(event.message.sharedPost.postId) || "",
          }
        : undefined,
    };
  }

  return normalized;
};

const startHeartbeat = () => {
  clearHeartbeat();
  heartbeatTimer = setInterval(() => {
    if (!connected || !socketTask) {
      return;
    }
    socketTask.send({ data: HEARTBEAT });
  }, HEARTBEAT_INTERVAL);
};

const cleanupSocketState = () => {
  connected = false;
  socketTask = null;
  clearHeartbeat();
  clearConnectTimeout();
  if (resolveConnectPromise) {
    resolveConnectPromise(false);
    resolveConnectPromise = null;
  }
  connectPromise = null;
};

const scheduleReconnect = () => {
  if (manuallyClosed || reconnectTimer || !getToken()) {
    return;
  }
  reconnectTimer = setTimeout(() => {
    reconnectTimer = null;
    void connectChatSocket();
  }, RECONNECT_DELAY);
};

const resolveSocketUrl = () => {
  const token = getToken();
  if (!token) {
    return "";
  }
  const apiBaseUrl = import.meta.env.VITE_API_BASE_URL || DEFAULT_API_BASE_URL;
  const defaultWsUrl = `${toWebSocketBaseUrl(apiBaseUrl)}/ws/chat`;
  const baseUrl = (import.meta.env.VITE_CHAT_WS_URL || defaultWsUrl).replace(/\/+$/, "");
  return `${baseUrl}/${encodeURIComponent(token)}`;
};

export const connectChatSocket = async () => {
  if (!getToken()) {
    return false;
  }
  if (connected) {
    return true;
  }
  if (connectPromise) {
    return connectPromise;
  }
  const url = resolveSocketUrl();
  if (!url) {
    return false;
  }

  manuallyClosed = false;
  clearReconnect();
  connectPromise = new Promise<boolean>((resolve) => {
    resolveConnectPromise = resolve;
  });
  connectTimeoutTimer = setTimeout(() => {
    if (resolveConnectPromise) {
      console.warn("chat socket connect timeout");
      resolveConnectPromise(false);
      resolveConnectPromise = null;
      connectPromise = null;
    }
    connectTimeoutTimer = null;
  }, CONNECT_TIMEOUT);

  const task = uni.connectSocket({ url }) as unknown as UniApp.SocketTask;
  socketTask = task;

  task.onOpen(() => {
    connected = true;
    startHeartbeat();
    console.info("chat socket connected");
  });

  task.onMessage((response) => {
    if (typeof response.data !== "string") {
      return;
    }
    try {
      const payload = JSON.parse(response.data);
      if (payload?.code && payload.code !== 200) {
        if (Number(payload.code) === HEARTBEAT_CODE) {
          return;
        }
        if (isUnauthorizedCode(payload.code)) {
          void forceLogout(payload.msg || "登录已失效，请重新登录");
          return;
        }
        console.warn("chat socket server response error", payload);
        return;
      }
      const event = normalizeChatEvent(payload?.result as ChatSocketEvent | undefined);
      if (event?.type) {
        if (event.type === "CHAT_CONNECTED" && resolveConnectPromise) {
          clearConnectTimeout();
          resolveConnectPromise(true);
          resolveConnectPromise = null;
          connectPromise = null;
        }
        emit(event);
      }
    } catch (error) {
      console.warn("parse chat socket message failed", error);
    }
  });

  task.onClose(() => {
    console.warn("chat socket closed");
    cleanupSocketState();
    scheduleReconnect();
  });

  task.onError((error) => {
    console.warn("chat socket error", error);
    cleanupSocketState();
    scheduleReconnect();
  });

  return connectPromise;
};

export const disconnectChatSocket = () => {
  manuallyClosed = true;
  clearReconnect();
  clearHeartbeat();
  clearConnectTimeout();
  connected = false;
  if (resolveConnectPromise) {
    resolveConnectPromise(false);
    resolveConnectPromise = null;
  }
  connectPromise = null;
  if (socketTask) {
    socketTask.close({});
    socketTask = null;
  }
};

export const subscribeChatSocket = (listener: ChatSocketListener) => {
  listeners.add(listener);
  return () => {
    listeners.delete(listener);
  };
};

export const isChatSocketConnected = () => connected;

export const sendChatSocketPayload = (payload: Record<string, unknown>) => {
  if (!socketTask || !connected) {
    console.warn("chat socket payload dropped because socket is not connected", payload);
    return false;
  }
  socketTask.send({
    data: JSON.stringify(payload),
  });
  return true;
};
