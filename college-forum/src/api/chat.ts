import http from "@/utils/http";
import type {PageResult, ResData} from "@/types/http";

export interface ChatSessionItem {
  id: string;
  targetUserId: string;
  targetUserName: string;
  targetUserAvatar?: string;
  targetUserAvatarUrl?: string;
  targetUserBio?: string;
  targetUserMajor?: string;
  lastMessage?: string;
  lastMessageTime?: string;
  unreadCount: number;
  online?: boolean;
}

export interface ChatMessageItem {
  id: string;
  sessionId: string;
  senderId: string;
  receiverId: string;
  senderName?: string;
  senderAvatar?: string;
  senderAvatarUrl?: string;
  content: string;
  messageType: number;
  bizType?: number;
  bizId?: string;
  sharedPost?: {
    postId: string;
    title: string;
    summary: string;
    forumName?: string;
    authorName?: string;
    coverImage?: string;
    coverUrl?: string;
  };
  isRead: boolean;
  self: boolean;
  createTime: string;
  peerRead?: boolean;
}

export interface SendChatMessageParams {
  sessionId?: string;
  targetUserId?: string;
  content: string;
  messageType?: number;
}

export interface ChatSocketEvent {
  type:
    | "CHAT_MESSAGE"
    | "CHAT_SESSION_UPDATE"
    | "CHAT_READ"
    | "CHAT_TYPING"
    | "CHAT_ONLINE_STATUS"
    | "CHAT_REVOKE"
    | "CHAT_CONNECTED";
  message?: ChatMessageItem;
  session?: ChatSessionItem;
  sessionId?: string;
  readerId?: string;
  userId?: string;
  online?: boolean;
  typing?: boolean;
}

export const chatSessionListApi = (params?: { pageNum?: number; pageSize?: number }) => {
  return http.get<ResData<PageResult<ChatSessionItem>>>("/app/chat/session/list", { params });
};

export const chatMessageListApi = (sessionId: string, params?: { pageNum?: number; pageSize?: number }) => {
  return http.get<ResData<PageResult<ChatMessageItem>>>(`/app/chat/session/${sessionId}/messages`, { params });
};

export const readChatSessionApi = (sessionId: string) => {
  return http.post<ResData<boolean>>(`/app/chat/session/${sessionId}/read`);
};

export const deleteChatSessionApi = (sessionId: string) => {
  return http.delete<ResData<boolean>>(`/app/chat/session/${sessionId}`);
};

export const sendChatMessageApi = (data: SendChatMessageParams) => {
  return http.post<ResData<ChatMessageItem>>("/app/chat/message", data);
};

export const revokeChatMessageApi = (messageId: string) => {
  return http.post<ResData<boolean>>(`/app/chat/message/${messageId}/revoke`);
};
