import http from "@/utils/http";
import type {PageResult, ResData} from "@/types/http";

export interface NoticeItem {
  id: string;
  noticeType: number;
  title: string;
  content: string;
  isRead: boolean;
  bizId?: string;
  bizType?: number;
  createTime: string;
}

export interface NoticeUnread {
  mention: number;
  like: number;
  system: number;
}

export const noticeListApi = (params?: { type?: string; pageNum?: number; pageSize?: number }) => {
  return http.get<ResData<PageResult<NoticeItem>>>("/app/notice/list", { params });
};

export const noticeUnreadCountApi = () => {
  return http.get<ResData<NoticeUnread>>("/app/notice/unread-count");
};

export const readNoticeApi = (id: string) => {
  return http.post<ResData<boolean>>(`/app/notice/${id}/read`);
};

export const readAllNoticeApi = (params?: { type?: string }) => {
  return http.post<ResData<boolean>>("/app/notice/read-all", {}, { params });
};
