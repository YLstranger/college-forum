import http from "@/utils/http";
import type {ResData} from "@/types/http";

export interface ForumItem {
  id: string;
  forumName: string;
  description: string;
  icon?: string;
  iconUrl?: string;
  sortOrder: number;
  postCount: number;
}

export const forumListApi = () => {
  return http.get<ResData<ForumItem[]>>("/app/forum/list");
};
