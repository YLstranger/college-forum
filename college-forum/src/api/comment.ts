import http from "@/utils/http";
import type {PageResult, ResData} from "@/types/http";

export interface CommentItem {
  id: string;
  postId: string;
  parentId?: string;
  rootId?: string;
  replyCommentId?: string;
  replyUserId?: string;
  replyUserName?: string;
  content: string;
  likeCount: number;
  liked: boolean;
  authorId?: string;
  authorName: string;
  authorAvatar?: string;
  authorAvatarUrl?: string;
  deletable: boolean;
  deleted?: boolean;
  replyCount?: number;
  children?: CommentItem[];
  createTime: string;
}

export interface CommentQuery {
  postId: string;
  pageNum?: number;
  pageSize?: number;
}

export interface CommentCreateParams {
  postId: string;
  parentId?: string;
  replyCommentId?: string;
  replyUserId?: string;
  content: string;
}

export const commentListApi = (params: CommentQuery) => {
  return http.get<ResData<PageResult<CommentItem>>>("/app/comment/list", { params });
};

export const commentDetailApi = (id: string) => {
  return http.get<ResData<CommentItem>>(`/app/comment/${id}`);
};

export const createCommentApi = (data: CommentCreateParams) => {
  return http.post<ResData<boolean>>("/app/comment", data);
};

export const deleteCommentApi = (id: string) => {
  return http.delete<ResData<boolean>>(`/app/comment/${id}`);
};

export const likeCommentApi = (id: string) => {
  return http.post<ResData<boolean>>(`/app/comment/${id}/like`);
};

export const unlikeCommentApi = (id: string) => {
  return http.delete<ResData<boolean>>(`/app/comment/${id}/like`);
};
