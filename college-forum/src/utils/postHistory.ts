import type {PostDetail} from "@/api/post";

export interface PostHistoryItem {
  id: string;
  title: string;
  content: string;
  forumName?: string;
  coverImage?: string;
  coverUrl?: string;
  authorName?: string;
  viewCount: number;
  likeCount: number;
  commentCount: number;
  createTime: string;
  viewedAt: string;
}

const STORAGE_KEY = "forum_post_browse_history";
const MAX_HISTORY_SIZE = 50;

const safeReadHistory = (): PostHistoryItem[] => {
  try {
    const data = uni.getStorageSync(STORAGE_KEY);
    return Array.isArray(data) ? data : [];
  } catch {
    return [];
  }
};

export const getPostHistoryList = () => {
  return safeReadHistory();
};

export const clearPostHistory = () => {
  uni.removeStorageSync(STORAGE_KEY);
};

export const recordPostHistory = (post: PostDetail) => {
  if (!post?.id) return;
  const nextItem: PostHistoryItem = {
    id: post.id,
    title: post.title,
    content: post.content,
    forumName: post.forumName,
    coverImage: post.coverImage,
    coverUrl: post.coverUrl,
    authorName: post.authorName,
    viewCount: post.viewCount,
    likeCount: post.likeCount,
    commentCount: post.commentCount,
    createTime: post.createTime,
    viewedAt: new Date().toISOString(),
  };
  const list = safeReadHistory().filter((item) => item.id !== post.id);
  list.unshift(nextItem);
  uni.setStorageSync(STORAGE_KEY, list.slice(0, MAX_HISTORY_SIZE));
};
