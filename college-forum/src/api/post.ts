import http from "@/utils/http";
import type {PageResult, ResData} from "@/types/http";

export interface PostItem {
  id: string;
  forumId: string;
  forumName: string;
  title: string;
  content: string;
  coverImage?: string;
  coverUrl?: string;
  authorId?: string;
  authorName: string;
  authorAvatar?: string;
  authorAvatarUrl?: string;
  authorFollowed?: boolean;
  viewCount: number;
  likeCount: number;
  commentCount: number;
  collectCount: number;
  liked: boolean;
  collected: boolean;
  isTop: boolean;
  isEssence: boolean;
  createTime: string;
}

export interface PostDetail extends PostItem {
  contentHtml?: string;
  liked: boolean;
  collected: boolean;
  recentLikeUsers?: PostLikeUser[];
}

export interface PostLikeUser {
  id: string;
  username: string;
  nickName: string;
  avatar?: string;
  avatarUrl?: string;
}

export interface PostHistoryItem {
  id: string;
  postId: string;
  forumId?: string;
  forumName?: string;
  title: string;
  content: string;
  coverImage?: string;
  coverUrl?: string;
  authorId?: string;
  authorName?: string;
  viewCount: number;
  likeCount: number;
  commentCount: number;
  collectCount: number;
  createTime: string;
  viewedAt: string;
  historyViewCount: number;
}

export interface PostQuery {
  pageNum?: number;
  pageSize?: number;
  authorId?: string;
  forumId?: string;
  status?: number;
  scene?: "today" | "second-hand" | "active";
  sort?: "latest" | "hot" | "essence";
}

export interface PublishPostParams {
  forumId: string;
  title: string;
  content: string;
  contentHtml?: string;
  coverImage?: string;
}

export interface SharePostToFriendParams {
  targetUserId: string;
  shareNote?: string;
}

export interface SharePostToFriendResult {
  messageId: string;
  sessionId: string;
  targetUserId: string;
}

export const postListApi = (params: PostQuery) => {
  return http.get<ResData<PageResult<PostItem>>>("/app/post/list", { params });
};

export const myPostListApi = (params: PostQuery) => {
  return http.get<ResData<PageResult<PostItem>>>("/app/post/my", { params });
};

export const myCollectedPostListApi = (params?: PostQuery) => {
  return http.get<ResData<PageResult<PostItem>>>("/app/post/my/collect", { params });
};

export const myLikedPostListApi = (params?: PostQuery) => {
  return http.get<ResData<PageResult<PostItem>>>("/app/post/my/like", { params });
};

export const myReceivedLikedPostListApi = (params?: PostQuery) => {
  return http.get<ResData<PageResult<PostItem>>>("/app/post/my/received-like", { params });
};

export const postDetailApi = (id: string) => {
  return http.get<ResData<PostDetail>>(`/app/post/${id}`);
};

export const recordPostHistoryApi = (id: string) => {
  return http.post<ResData<boolean>>(`/app/post/${id}/history`);
};

export const postHistoryPageApi = (params?: { pageNum?: number; pageSize?: number }) => {
  return http.get<ResData<PageResult<PostHistoryItem>>>("/app/post/history", { params });
};

export const clearPostHistoryApi = () => {
  return http.delete<ResData<boolean>>("/app/post/history");
};

export const publishPostApi = (data: PublishPostParams) => {
  return http.post<ResData<boolean>>("/app/post", data);
};

export const likePostApi = (id: string) => {
  return http.post<ResData<boolean>>(`/app/post/${id}/like`);
};

export const unlikePostApi = (id: string) => {
  return http.delete<ResData<boolean>>(`/app/post/${id}/like`);
};

export const collectPostApi = (id: string) => {
  return http.post<ResData<boolean>>(`/app/post/${id}/collect`);
};

export const uncollectPostApi = (id: string) => {
  return http.delete<ResData<boolean>>(`/app/post/${id}/collect`);
};

export const sharePostApi = (id: string) => {
  return http.post<ResData<boolean>>(`/app/post/${id}/share`);
};

export const sharePostToFriendApi = (id: string, data: SharePostToFriendParams) => {
  return http.post<ResData<SharePostToFriendResult>>(`/app/post/${id}/share/friend`, data);
};
