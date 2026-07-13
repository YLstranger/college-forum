import http from "@/utils/http";
import type {PageResult, ResData} from "@/types/http";

export interface CurrentUser {
  id: string;
  username: string;
  nickName: string;
  realName?: string;
  sex?: string;
  avatar?: string;
  avatarUrl?: string;
  bio: string;
  college?: string;
  grade?: string;
  major: string;
  backgroundUrl: string;
  fans: number;
  following: number;
  likes: number;
  collectCount: number;
  postCount: number;
  draftCount: number;
  visitCount: number;
}

export interface UserProfile {
  id: string;
  username: string;
  nickName: string;
  avatar?: string;
  avatarUrl?: string;
  bio: string;
  college?: string;
  grade?: string;
  major?: string;
  followed: boolean;
  fans: number;
  following: number;
  postCount: number;
}

export interface UserRelationItem {
  id: string;
  username: string;
  nickName: string;
  avatar?: string;
  avatarUrl?: string;
  bio: string;
  major: string;
  followed: boolean;
  createTime: string;
}

export interface UpdateUserBioParams {
  bio: string;
}

export interface UpdateUserProfileParams {
  nickName: string;
  sex: string;
}

export const currentUserApi = () => {
  return http.get<ResData<CurrentUser>>("/app/user/me");
};

export const userProfileApi = (userId: string) => {
  return http.get<ResData<UserProfile>>(`/app/user/${userId}/profile`);
};

export const updateUserBioApi = (data: UpdateUserBioParams) => {
  return http.put<ResData<boolean>>("/app/user/me/bio", data);
};

export const updateUserProfileApi = (data: UpdateUserProfileParams) => {
  return http.put<ResData<boolean>>("/app/user/me/profile", data);
};

export const followUserApi = (userId: string) => {
  return http.post<ResData<boolean>>(`/app/user/${userId}/follow`);
};

export const unfollowUserApi = (userId: string) => {
  return http.delete<ResData<boolean>>(`/app/user/${userId}/follow`);
};

export const followerListApi = (userId: string, params?: { pageNum?: number; pageSize?: number }) => {
  return http.get<ResData<PageResult<UserRelationItem>>>(`/app/user/${userId}/followers`, { params });
};

export const followingListApi = (userId: string, params?: { pageNum?: number; pageSize?: number }) => {
  return http.get<ResData<PageResult<UserRelationItem>>>(`/app/user/${userId}/following`, { params });
};
