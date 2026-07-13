<template>
  <page-meta page-style="background:#f6f8ff;"></page-meta>

  <view class="detail-page">
    <view class="detail-nav" :style="{ paddingTop: `${statusBarHeight}px` }">
      <view class="detail-nav-bar">
        <view class="detail-nav-back" @click="goBack">
          <view class="detail-nav-back-glyph"></view>
        </view>
        <text class="detail-nav-title">帖子详情</text>
        <view class="detail-nav-side"></view>
      </view>
    </view>

    <view v-if="post" class="detail-shell">
      <view class="hero-card">
        <view class="author-row">
          <view class="author-main">
            <view class="author-avatar-shell author-entry" @click="goUserHomeFromPost">
              <image
                  v-if="post.authorAvatarUrl || post.authorAvatar"
                  :src="post.authorAvatarUrl || post.authorAvatar"
                  mode="aspectFill"
                  class="author-avatar"
              />
              <view v-else class="author-avatar avatar-fallback">{{ authorInitial }}</view>
            </view>

            <view class="author-meta author-entry" @click="goUserHomeFromPost">
              <view class="author-name-row">
                <text class="author-name">{{ post.authorName || "匿名同学" }}</text>
                <text v-if="post.isTop" class="status-tag status-tag-top">置顶</text>
                <text v-if="post.isEssence" class="status-tag status-tag-essence">精华</text>
              </view>

              <view class="author-subline">
                <view class="forum-dot"></view>
                <text class="author-subtext">{{ post.forumName || "校园论坛" }}</text>
                <text class="sub-separator">·</text>
                <text class="author-subtext">{{ formatDate(post.createTime) }}</text>
              </view>
            </view>
          </view>

          <view
              v-if="post.authorId && post.authorId !== currentUserId"
              class="follow-btn"
              :class="{ active: post.authorFollowed, loading: followLoading }"
              @click="toggleFollowAuthor"
          >
            <text v-if="!post.authorFollowed" class="follow-plus">+</text>
            <text class="follow-text">
              {{ followLoading ? "处理中" : post.authorFollowed ? "已关注" : "关注" }}
            </text>
          </view>
        </view>

        <view class="content-block">
          <text class="post-title">{{ post.title }}</text>
          <text class="post-content">{{ post.content }}</text>
        </view>

        <image
            v-if="post.coverUrl || post.coverImage"
            :src="post.coverUrl || post.coverImage"
            class="cover-image"
            mode="aspectFill"
        />
      </view>

      <view class="post-stats">
        <view class="post-stats-head">
          <text class="post-stats-title">互动小结</text>
          <text class="post-stats-desc">大家的支持是我继续分享的动力～</text>
        </view>

        <view class="post-stats-grid">
          <view class="post-stat">
            <view class="post-stat-icon post-stat-icon-view">
              <text class="iconfont post-stat-glyph icon-eye-line"></text>
            </view>
            <text class="post-stat-value">{{ post.viewCount }}</text>
            <text class="post-stat-label">浏览</text>
          </view>

          <view class="post-stat">
            <view class="post-stat-icon post-stat-icon-like">
              <text class="iconfont post-stat-glyph icon-thumb-up-line"></text>
            </view>
            <text class="post-stat-value">{{ post.likeCount }}</text>
            <text class="post-stat-label">点赞</text>
          </view>

          <view class="post-stat">
            <view class="post-stat-icon post-stat-icon-comment">
              <text class="iconfont post-stat-glyph icon-icon_comment_line"></text>
            </view>
            <text class="post-stat-value">{{ post.commentCount }}</text>
            <text class="post-stat-label">回复</text>
          </view>

          <view class="post-stat">
            <view class="post-stat-icon post-stat-icon-collect">
              <text class="iconfont post-stat-glyph icon-star-line"></text>
            </view>
            <text class="post-stat-value">{{ post.collectCount }}</text>
            <text class="post-stat-label">收藏</text>
          </view>
        </view>

        <view class="post-stats-foot">
          <template v-if="post.recentLikeUsers?.length">
            <view class="post-stats-users">
              <view
                v-for="(item, index) in post.recentLikeUsers"
                :key="item.id"
                class="stats-user-avatar"
                :class="[`stats-user-avatar-${index + 1}`]"
              >
                <image
                  v-if="item.avatarUrl || item.avatar"
                  :src="item.avatarUrl || item.avatar"
                  mode="aspectFill"
                  class="stats-user-image"
                />
                <view v-else class="stats-user-fallback">
                  {{ getInitial(item.nickName || item.username) }}
                </view>
              </view>
            </view>
            <text class="post-stats-foot-text">{{ likeSummaryText }}</text>
          </template>
          <text v-else class="post-stats-foot-text">还没有人点赞，来成为第一个吧</text>
        </view>
      </view>

      <view class="comment-card">
        <view class="comment-header">
          <view class="comment-heading">
            <text class="comment-title">评论区</text>
          </view>
          <text class="comment-count">{{ totalCommentCount }}条</text>
        </view>
      </view>

      <view v-if="comments.length" class="comment-list">
        <view
            v-for="item in comments"
            :id="`comment-${item.id}`"
            :key="item.id"
            class="comment-item"
            :class="{ active: highlightedCommentId === item.id, deleted: item.deleted }"
            @click="!item.deleted && prepareReply(item)"
        >
          <view class="comment-top">
            <view class="comment-user">
              <image
                  v-if="item.authorAvatarUrl || item.authorAvatar"
                  :src="item.authorAvatarUrl || item.authorAvatar"
                  mode="aspectFill"
                  class="comment-avatar"
                  @click.stop="goUserHomeFromComment(item)"
              />
              <view v-else class="comment-avatar avatar-fallback comment-fallback" @click.stop="goUserHomeFromComment(item)">
                {{ getInitial(item.authorName) }}
              </view>
              <view class="comment-user-info">
                <view class="comment-meta-row">
                  <text class="comment-author">{{ item.authorName }}</text>
                </view>
              </view>
            </view>

            <text class="comment-more" @click.stop="openCommentMore(item)">···</text>
          </view>

          <text class="comment-content" :class="{ 'comment-content-deleted': item.deleted }">
            {{ item.replyUserName ? `回复 ${item.replyUserName}：${item.content}` : item.content }}
          </text>

          <view class="comment-actions">
            <view class="comment-actions-left">
              <text class="comment-time comment-time-inline">{{ formatDate(item.createTime) }}</text>
              <text v-if="!item.deleted" class="comment-reply-text" @click.stop="prepareReply(item)">回复</text>
            </view>
            <view
              v-if="!item.deleted"
              class="comment-like comment-like-top"
              :class="{ active: item.liked }"
              @click.stop="toggleCommentLike(item)"
            >
              <text
                class="iconfont detail-action-icon comment-like-icon comment-like-top-icon"
                :class="item.liked ? 'icon-likefill liked-icon' : 'icon-like'"
              ></text>
              <text class="comment-like-text comment-like-top-text">{{ item.likeCount }}</text>
            </view>
          </view>

          <view
            v-if="item.children?.length && shouldShowReplyToggle(item) && !isReplyExpanded(item.id)"
            class="reply-pill"
            @click.stop="toggleReplyExpand(item.id)"
          >
            <text class="reply-pill-text">查看 {{ item.replyCount || item.children.length }} 条回复</text>
            <text class="reply-pill-arrow">›</text>
          </view>

          <view
            v-if="item.children?.length && (!shouldShowReplyToggle(item) || isReplyExpanded(item.id))"
            class="reply-thread"
          >
            <view class="reply-thread-body">
              <view
                v-for="reply in visibleReplies(item)"
                :id="`comment-${reply.id}`"
                :key="reply.id"
                class="reply-item"
                :class="{ active: highlightedCommentId === reply.id, deleted: reply.deleted }"
                @click="!reply.deleted && prepareReply(reply)"
              >
                <view class="reply-top">
                  <view class="reply-user">
                    <image
                      v-if="reply.authorAvatarUrl || reply.authorAvatar"
                      :src="reply.authorAvatarUrl || reply.authorAvatar"
                      mode="aspectFill"
                      class="reply-avatar"
                      @click.stop="goUserHomeFromComment(reply)"
                    />
                    <view v-else class="reply-avatar avatar-fallback reply-fallback" @click.stop="goUserHomeFromComment(reply)">
                      {{ getInitial(reply.authorName) }}
                    </view>
                    <view class="reply-user-info">
                      <view class="reply-author-row">
                        <text class="reply-author">{{ reply.authorName }}</text>
                        <template v-if="reply.replyUserName">
                          <text class="reply-link-text">回复</text>
                          <text class="reply-target">{{ reply.replyUserName }}</text>
                        </template>
                      </view>
                    </view>
                  </view>

                  <text class="comment-more reply-more" @click.stop="openCommentMore(reply)">···</text>
                </view>

                <text class="reply-content" :class="{ 'reply-content-deleted': reply.deleted }">
                  {{ reply.content }}
                </text>

                <view class="reply-actions">
                  <view class="comment-actions-left">
                    <text class="reply-time">{{ formatDate(reply.createTime) }}</text>
                    <text v-if="!reply.deleted" class="comment-reply-text" @click.stop="prepareReply(reply)">回复</text>
                  </view>
                  <view
                    v-if="!reply.deleted"
                    class="comment-like comment-like-top"
                    :class="{ active: reply.liked }"
                    @click.stop="toggleCommentLike(reply)"
                  >
                    <text
                      class="iconfont detail-action-icon comment-like-icon comment-like-top-icon"
                      :class="reply.liked ? 'icon-likefill liked-icon' : 'icon-like'"
                    ></text>
                    <text class="comment-like-text comment-like-top-text">{{ reply.likeCount }}</text>
                  </view>
                </view>
              </view>

              <view
                v-if="shouldShowReplyToggle(item)"
                class="reply-expand"
                @click.stop="toggleReplyExpand(item.id)"
              >
                <text class="reply-expand-text">
                  {{ isReplyExpanded(item.id) ? "收起回复" : `展开全部 ${item.replyCount || item.children.length} 条回复` }}
                </text>
              </view>
            </view>
          </view>
        </view>
      </view>

      <view v-else class="empty-panel">
        <text class="empty-title">还没有评论</text>
        <text class="empty-desc">你可以成为第一个发言的人。</text>
      </view>

      <view v-if="showSharePanel" class="share-mask" @click="closeSharePanel">
        <view class="share-sheet" @click.stop>
          <view class="share-sheet-head">
            <view>
              <text class="share-sheet-title">分享给关注好友</text>
              <text class="share-sheet-subtitle">{{ post.title }}</text>
            </view>
            <view
                class="share-sheet-select-all"
                :class="{ active: allShareSelected }"
                @click="toggleSelectAllShareContacts"
            >
              {{ allShareSelected ? "取消全选" : "全选" }}
            </view>
          </view>

          <view class="share-note-box">
            <input
                v-model.trim="shareNote"
                class="share-note-input"
                maxlength="200"
                placeholder="给好友捎句话（选填）"
                placeholder-class="share-note-placeholder"
            />
          </view>

          <scroll-view class="share-friend-scroll" scroll-y="true" show-scrollbar="false">
            <view
                v-for="item in shareContacts"
                :key="item.id"
                class="share-friend-item"
                :class="{ active: selectedShareUserIds.includes(item.id) }"
                @click="toggleShareContact(item.id)"
            >
              <image
                  :src="item.avatarUrl || item.avatar || defaultAvatar(item.nickName)"
                  mode="aspectFill"
                  class="share-friend-avatar"
              ></image>
              <view class="share-friend-main">
                <text class="share-friend-name">{{ item.nickName }}</text>
                <text class="share-friend-desc">{{ item.bio || item.major || "已关注好友" }}</text>
              </view>
              <view class="share-friend-check" :class="{ active: selectedShareUserIds.includes(item.id) }"></view>
            </view>

            <view v-if="!shareLoading && !shareContacts.length" class="share-empty">
              <u-icon name="account" size="46" color="#c4cde3"></u-icon>
              <text class="share-empty-title">还没有可分享的好友</text>
              <text class="share-empty-desc">先去广场或主页关注同学，再回来分享帖子。</text>
            </view>
          </scroll-view>

          <view class="share-sheet-foot">
            <view class="share-cancel-btn" @click="closeSharePanel">取消</view>
            <view
                class="share-submit-btn"
                :class="{ disabled: shareLoading || shareSending || !selectedShareUserIds.length }"
                @click="submitPostShare"
            >
              {{
                shareSending ? "发送中" : `发送给好友${selectedShareUserIds.length ? ` (${selectedShareUserIds.length})` : ""}`
              }}
            </view>
          </view>
        </view>
      </view>
    </view>

    <view class="bottom-safe-space"></view>
  </view>
  <view v-if="post" class="bottom-bar">
    <view class="bottom-action bottom-share-btn" @click="openSharePanel">
      <view class="bottom-share-icon">
        <text class="iconfont detail-action-icon bottom-big-icon bottom-share-glyph icon-share"></text>
      </view>
      <text class="bottom-action-label">分享</text>
    </view>

    <view class="comment-entry">
      <input
          v-model="commentText"
          class="comment-entry-input"
          :focus="focusCommentInput"
          type="text"
          maxlength="1000"
          confirm-type="send"
          :placeholder="replyTarget ? `回复 ${replyTarget.authorName}...` : '写下你的看法...'"
          placeholder-class="comment-entry-placeholder"
          @focus="handleCommentFocus"
          @blur="focusCommentInput = false"
          @confirm="submitComment"
      />
    </view>

    <view
        class="bottom-send-btn"
        :class="{ disabled: commentLoading || !commentText.trim() }"
        @click="submitComment"
    >
      {{ commentLoading ? "发送中" : "发送" }}
    </view>

    <view
        class="bottom-icon-action bottom-like-action"
        :class="{ active: post.liked }"
        @click="toggleLike"
    >
      <text
        class="iconfont detail-action-icon bottom-big-icon"
        :class="post.liked ? 'icon-likefill liked-icon' : 'icon-like'"
      ></text>
      <text class="bottom-icon-count">{{ post.likeCount }}</text>
    </view>

    <view
        class="bottom-icon-action bottom-collect-action"
        :class="{ active: post.collected }"
        @click="toggleCollect"
    >
      <text
        class="iconfont detail-action-icon bottom-big-icon detail-collection-icon"
        :class="post.collected ? 'icon-collection_fill collected-icon filled-collection' : 'icon-collection'"
      ></text>
      <text class="bottom-icon-count">{{ post.collectCount }}</text>
    </view>
  </view>
</template>

<script setup lang="ts">
import {computed, nextTick, ref} from "vue";
import {onLoad, onShareAppMessage, onShareTimeline} from "@dcloudio/uni-app";
import {
  collectPostApi,
  likePostApi,
  type PostDetail,
  postDetailApi,
  recordPostHistoryApi,
  sharePostApi,
  sharePostToFriendApi,
  uncollectPostApi,
  unlikePostApi,
} from "@/api/post";
import {
  type CommentItem,
  commentListApi,
  createCommentApi,
  deleteCommentApi,
  likeCommentApi,
  unlikeCommentApi,
} from "@/api/comment";
import {currentUserApi, followingListApi, followUserApi, unfollowUserApi, type UserRelationItem,} from "@/api/user";
import {ensureAuthorized, HOME_TAB} from "@/utils/auth";
import {navigateToUserHome} from "@/utils/user-home";

const post = ref<PostDetail | null>(null);
const postId = ref("");
const comments = ref<CommentItem[]>([]);
const commentText = ref("");
const commentLoading = ref(false);
const focusCommentInput = ref(false);
const replyTarget = ref<CommentItem | null>(null);
const highlightedCommentId = ref<string>();
const expandedReplyIds = ref<string[]>([]);
const showSharePanel = ref(false);
const shareContacts = ref<UserRelationItem[]>([]);
const shareLoading = ref(false);
const shareSending = ref(false);
const followLoading = ref(false);
const currentUserId = ref<string>();
const selectedShareUserIds = ref<string[]>([]);
const shareNote = ref("");
const statusBarHeight = uni.getSystemInfoSync().statusBarHeight || 20;

const authorInitial = computed(() => {
  const name = post.value?.authorName || "U";
  return name.slice(0, 1).toUpperCase();
});

const getInitial = (value: string) => (value || "U").slice(0, 1).toUpperCase();

const likeSummaryText = computed(() => {
  const detail = post.value;
  const users = detail?.recentLikeUsers || [];
  const total = detail?.likeCount || 0;
  if (!users.length || !total) {
    return "还没有人点赞，来成为第一个吧";
  }
  const names = users
    .map((item) => item.nickName || item.username)
    .filter(Boolean)
    .slice(0, 2);
  if (!names.length) {
    return `已有${total}人觉得很赞`;
  }
  const remains = Math.max(total - names.length, 0);
  if (!remains) {
    return `${names.join("、")}觉得很赞`;
  }
  return `${names.join("、")}等${total}人觉得很赞`;
});

const totalCommentCount = computed(() => {
  return post.value?.commentCount || comments.value.reduce((sum, item) => sum + 1 + (item.children?.length || 0), 0);
});

const allShareSelected = computed(() => {
  return shareContacts.value.length > 0 && selectedShareUserIds.value.length === shareContacts.value.length;
});

const defaultAvatar = (name?: string) => {
  const text = encodeURIComponent((name || "U").slice(0, 1).toUpperCase());
  return `https://via.placeholder.com/88x88/4b6bfb/ffffff?text=${text}`;
};

const padDateValue = (value: number) => String(value).padStart(2, "0");

const isSameDay = (left: Date, right: Date) => {
  return (
    left.getFullYear() === right.getFullYear()
    && left.getMonth() === right.getMonth()
    && left.getDate() === right.getDate()
  );
};

const formatDate = (value: string) => {
  if (!value) return "";
  const target = new Date(value);
  if (Number.isNaN(target.getTime())) {
    return value.replace("T", " ").slice(0, 16);
  }

  const now = new Date();
  const diff = now.getTime() - target.getTime();
  const minute = 60 * 1000;
  const hour = 60 * minute;
  const yesterday = new Date(now);
  yesterday.setDate(now.getDate() - 1);

  if (isSameDay(target, now)) {
    if (diff < minute) {
      return "刚刚";
    }
    if (diff < hour) {
      return `${Math.max(1, Math.floor(diff / minute))}分钟前`;
    }
    return `${Math.max(1, Math.floor(diff / hour))}小时前`;
  }

  if (isSameDay(target, yesterday)) {
    return `昨天 ${padDateValue(target.getHours())}:${padDateValue(target.getMinutes())}`;
  }

  if (target.getFullYear() === now.getFullYear()) {
    return `${padDateValue(target.getMonth() + 1)}-${padDateValue(target.getDate())}`;
  }

  return `${target.getFullYear()}-${padDateValue(target.getMonth() + 1)}-${padDateValue(target.getDate())}`;
};

const goUserHomeFromPost = () => {
  if (!post.value?.authorId) return;
  navigateToUserHome({ userId: post.value.authorId });
};

const goUserHomeFromComment = (item: CommentItem) => {
  if (!item.authorId || item.deleted) return;
  navigateToUserHome({ userId: item.authorId });
};

const canManageComment = (item: CommentItem) => {
  if (item.deleted) return false;
  if (item.deletable) return true;
  return Boolean(currentUserId.value && post.value?.authorId && currentUserId.value === post.value.authorId);
};

const goBack = () => {
  const pages = getCurrentPages();
  if (pages.length > 1) {
    uni.navigateBack();
    return;
  }
  uni.switchTab({url: HOME_TAB});
};

const focusComment = () => {
  if (!ensureAuthorized()) return;
  focusCommentInput.value = false;
  setTimeout(() => {
    focusCommentInput.value = true;
  }, 60);
};

const handleCommentFocus = () => {
  if (!ensureAuthorized()) return;
  focusCommentInput.value = true;
};

const prepareReply = (item: CommentItem) => {
  if (!ensureAuthorized()) return;
  if (item.deleted) {
    uni.showToast({ title: "该评论已删除，无法回复", icon: "none" });
    return;
  }
  replyTarget.value = item;
  focusComment();
};

const clearReplyTarget = () => {
  replyTarget.value = null;
};

const openCommentMore = (item: CommentItem) => {
  const itemList = ["举报", "复制"];
  if (canManageComment(item)) {
    itemList.push("删除");
  }
  uni.showActionSheet({
    itemList,
    success: async ({ tapIndex }) => {
      const action = itemList[tapIndex];
      if (action === "举报") {
        uni.showToast({ title: "已收到举报", icon: "none" });
        return;
      }
      if (action === "复制") {
        uni.setClipboardData({ data: item.content || "" });
        return;
      }
      if (action === "删除") {
        uni.showModal({
          title: "删除评论",
          content: "删除后将显示为“该评论已删除”，是否继续？",
          success: async (res) => {
            if (!res.confirm) return;
            await removeComment(item.id);
          },
        });
      }
    },
  });
};

const loadShareContacts = async () => {
  shareLoading.value = true;
  try {
    const currentUserRes = await currentUserApi();
    const userId = currentUserRes.data.result.id;
    currentUserId.value = userId;
    const res = await followingListApi(userId, {pageNum: 1, pageSize: 100});
    shareContacts.value = res.data.result.items;
  } finally {
    shareLoading.value = false;
  }
};

const loadCurrentUser = async () => {
  const res = await currentUserApi();
  currentUserId.value = res.data.result.id;
};

const closeSharePanel = () => {
  showSharePanel.value = false;
};

const openSharePanel = async () => {
  if (!post.value || !ensureAuthorized()) return;
  showSharePanel.value = true;
  selectedShareUserIds.value = [];
  if (!shareContacts.value.length && !shareLoading.value) {
    await loadShareContacts();
  }
};

const toggleShareContact = (userId: string) => {
  if (selectedShareUserIds.value.includes(userId)) {
    selectedShareUserIds.value = selectedShareUserIds.value.filter((id) => id !== userId);
    return;
  }
  selectedShareUserIds.value = [...selectedShareUserIds.value, userId];
};

const toggleSelectAllShareContacts = () => {
  if (!shareContacts.value.length) return;
  if (allShareSelected.value) {
    selectedShareUserIds.value = [];
    return;
  }
  selectedShareUserIds.value = shareContacts.value.map((item) => item.id);
};

const submitPostShare = async () => {
  if (!post.value || !selectedShareUserIds.value.length || shareLoading.value || shareSending.value) return;
  shareSending.value = true;
  try {
    const targets = shareContacts.value.filter((item) => selectedShareUserIds.value.includes(item.id));
    const resultList = await Promise.all(
        targets.map((item) =>
            sharePostToFriendApi(post.value!.id, {
              targetUserId: item.id,
              shareNote: shareNote.value || undefined,
            }),
        ),
    );
    const firstTarget = targets[0];
    const firstResult = resultList[0];
    closeSharePanel();
    shareNote.value = "";
    selectedShareUserIds.value = [];
    uni.showModal({
      title: "分享成功",
      content: `已发送给 ${targets.length} 位好友，是否前往聊天查看？`,
      confirmText: "去查看",
      success: (modalRes) => {
        if (!modalRes.confirm || !firstTarget || !firstResult) return;
        uni.navigateTo({
          url: `/pages/chat/detail?sessionId=${firstResult.data.result.sessionId}&targetUserId=${firstTarget.id}&name=${encodeURIComponent(firstTarget.nickName)}&major=${encodeURIComponent(firstTarget.major || "")}`,
        });
      },
    });
  } finally {
    shareSending.value = false;
  }
};

const toggleFollowAuthor = async () => {
  if (!post.value?.authorId || !ensureAuthorized() || followLoading.value) return;
  if (currentUserId.value && post.value.authorId === currentUserId.value) return;
  if (post.value.authorFollowed) {
    uni.showModal({
      title: "取消关注",
      content: "取消关注后将不再接收对方动态，是否继续？",
      confirmColor: "#6372f2",
      success: async (res) => {
        if (!res.confirm || !post.value?.authorId) return;
        followLoading.value = true;
        try {
          await unfollowUserApi(post.value.authorId);
          post.value.authorFollowed = false;
        } finally {
          followLoading.value = false;
        }
      },
    });
    return;
  }
  followLoading.value = true;
  try {
    await followUserApi(post.value.authorId);
    post.value.authorFollowed = true;
  } finally {
    followLoading.value = false;
  }
};

const loadComments = async () => {
  if (!postId.value) return;
  const res = await commentListApi({postId: postId.value, pageNum: 1, pageSize: 50});
  comments.value = buildCommentTree(res.data.result.items || []);
};

const buildCommentTree = (items: CommentItem[]) => {
  const map = new Map<string, CommentItem>();
  const roots: CommentItem[] = [];

  items.forEach((item) => {
    map.set(item.id, {
      ...item,
      children: item.children ? [...item.children] : [],
    });
  });

  map.forEach((item) => {
    if (item.children?.length) {
      item.children = item.children
        .map((child) => map.get(child.id) || child)
        .sort((a, b) => String(a.createTime).localeCompare(String(b.createTime)));
      item.replyCount = item.children.length;
      roots.push(item);
      return;
    }

    const rootId = item.rootId || item.parentId;
    if (rootId && rootId !== item.id && map.has(rootId)) {
      const root = map.get(rootId)!;
      const currentChildren = root.children || [];
      if (!currentChildren.some((child) => child.id === item.id)) {
        root.children = [...currentChildren, item].sort((a, b) => String(a.createTime).localeCompare(String(b.createTime)));
      }
      root.replyCount = (root.children || []).length;
      return;
    }

    const parentId = item.parentId;
    if (parentId && parentId !== item.id && map.has(parentId)) {
      const parent = map.get(parentId)!;
      const currentChildren = parent.children || [];
      if (!currentChildren.some((child) => child.id === item.id)) {
        parent.children = [...currentChildren, item].sort((a, b) => String(a.createTime).localeCompare(String(b.createTime)));
      }
      parent.replyCount = (parent.children || []).length;
      return;
    }

    if (!roots.some((root) => root.id === item.id)) {
      roots.push(item);
    }
  });

  return roots
    .filter((item, index, list) => list.findIndex((root) => root.id === item.id) === index)
    .map((item) => ({
      ...item,
      children: (item.children || []).sort((a, b) => String(a.createTime).localeCompare(String(b.createTime))),
      replyCount: item.replyCount ?? item.children?.length ?? 0,
    }))
    .sort((a, b) => String(a.createTime).localeCompare(String(b.createTime)));
};

const isReplyExpanded = (commentId: string) => {
  return expandedReplyIds.value.includes(commentId);
};

const toggleReplyExpand = (commentId: string) => {
  if (isReplyExpanded(commentId)) {
    expandedReplyIds.value = expandedReplyIds.value.filter((id) => id !== commentId);
    return;
  }
  expandedReplyIds.value = [...expandedReplyIds.value, commentId];
};

const visibleReplies = (item: CommentItem) => {
  const list = item.children || [];
  if (shouldShowReplyToggle(item)) {
    return isReplyExpanded(item.id) ? list : [];
  }
  return list;
};

const shouldShowReplyToggle = (item: CommentItem) => {
  return (item.children?.length || 0) > 2;
};

const scrollToComment = async (commentId?: string) => {
  if (!commentId) return;
  highlightedCommentId.value = commentId;
  await nextTick();
  setTimeout(() => {
    uni.pageScrollTo({
      selector: `#comment-${commentId}`,
      duration: 280,
      offsetTop: 96,
    });
  }, 80);
  setTimeout(() => {
    if (highlightedCommentId.value === commentId) {
      highlightedCommentId.value = undefined;
    }
  }, 2600);
};

const toggleLike = async () => {
  if (!post.value || !ensureAuthorized()) return;
  if (post.value.liked) {
    await unlikePostApi(post.value.id);
    post.value.liked = false;
    post.value.likeCount = Math.max(post.value.likeCount - 1, 0);
    return;
  }
  await likePostApi(post.value.id);
  post.value.liked = true;
  post.value.likeCount += 1;
};

const toggleCollect = async () => {
  if (!post.value || !ensureAuthorized()) return;
  if (post.value.collected) {
    await uncollectPostApi(post.value.id);
    post.value.collected = false;
    post.value.collectCount = Math.max(post.value.collectCount - 1, 0);
    return;
  }
  await collectPostApi(post.value.id);
  post.value.collected = true;
  post.value.collectCount += 1;
};

const submitComment = async () => {
  const content = commentText.value.trim();
  if (commentLoading.value) return;
  if (!ensureAuthorized()) return;
  if (!content || !postId.value) {
    uni.showToast({title: "请先输入评论内容", icon: "none"});
    return;
  }
  commentLoading.value = true;
  try {
    await createCommentApi({
      postId: postId.value,
      parentId: replyTarget.value ? (replyTarget.value.parentId || replyTarget.value.rootId || replyTarget.value.id) : undefined,
      replyCommentId: replyTarget.value?.id,
      replyUserId: replyTarget.value?.authorId,
      content,
    });
    commentText.value = "";
    clearReplyTarget();
    focusCommentInput.value = false;
    if (post.value) {
      post.value.commentCount += 1;
    }
    await loadComments();
  } finally {
    commentLoading.value = false;
  }
};

const removeComment = async (id: string) => {
  if (!ensureAuthorized()) return;
  await deleteCommentApi(id);
  await loadComments();
};

const toggleCommentLike = async (item: CommentItem) => {
  if (!ensureAuthorized()) return;
  if (item.deleted) {
    uni.showToast({ title: "该评论已删除", icon: "none" });
    return;
  }
  if (item.liked) {
    await unlikeCommentApi(item.id);
    item.liked = false;
    item.likeCount = Math.max(item.likeCount - 1, 0);
    return;
  }
  await likeCommentApi(item.id);
  item.liked = true;
  item.likeCount += 1;
};

const buildSharePayload = () => ({
  title: post.value?.title || "帖子详情",
  path: `/pages/post/detail?id=${postId.value}`,
  imageUrl: post.value?.coverUrl || post.value?.coverImage || "",
});

const recordShare = async () => {
  if (!postId.value) return;
  try {
    await sharePostApi(postId.value);
  } catch (error) {
    console.warn("share record failed", error);
  }
};

onShareAppMessage(() => {
  void recordShare();
  return buildSharePayload();
});

onShareTimeline(() => {
  void recordShare();
  return buildSharePayload();
});

onLoad(async (options) => {
  postId.value = String(options?.id || "");
  const commentId = options?.commentId ? String(options.commentId) : "";
  if (!postId.value) return;

  if (options?.comment === "1" && !commentId) {
    setTimeout(() => {
      focusCommentInput.value = true;
    }, 200);
  }

  try {
    if (ensureAuthorized()) {
      await loadCurrentUser();
    }
    const postRes = await postDetailApi(postId.value);
    post.value = postRes.data.result;
    if (ensureAuthorized()) {
      void recordPostHistoryApi(postId.value).catch((error) => {
        console.warn("record history failed", error);
      });
    }
    await loadComments();
    await scrollToComment(commentId || undefined);
  } catch {
    post.value = null;
  }
});
</script>

<style lang="scss" scoped>
.detail-page {
  min-height: 100vh;
  padding: 0 26rpx 0;
  background: #ffffff;
  box-sizing: border-box;
}

.detail-nav {
  position: sticky;
  top: 0;
  z-index: 60;
  margin: 0 -26rpx;
  padding-left: 26rpx;
  padding-right: 26rpx;
  background: rgba(255, 255, 255, 0.96);
  backdrop-filter: blur(14px);
}

.detail-nav-bar {
  height: 92rpx;
  display: flex;
  align-items: center;
  justify-content: space-between;
}

.detail-nav-back,
.detail-nav-side {
  width: 88rpx;
  height: 88rpx;
  flex-shrink: 0;
  display: flex;
  align-items: center;
}

.detail-nav-back {
  width: 64rpx;
  height: 64rpx;
  justify-content: flex-start;
  border-radius: 0;
  background: transparent;
  border: 0;
  box-shadow: none;
}

.detail-nav-back-glyph {
  position: relative;
  width: 22rpx;
  height: 22rpx;
  flex-shrink: 0;
  border-left: 4rpx solid #111827;
  border-bottom: 4rpx solid #111827;
  background: transparent;
  border-radius: 3rpx;
  transform: rotate(45deg);
  margin-left: 8rpx;
}

.detail-nav-side {
  justify-content: flex-end;
}

.detail-nav-title {
  font-size: 32rpx;
  font-weight: 700;
  color: #223662;
}

.detail-shell {
  display: flex;
  flex-direction: column;
  gap: 24rpx;
}

.hero-card {
  padding: 26rpx 0 0;
  background: #ffffff;
}

.author-row,
.author-main,
.author-name-row,
.author-subline,
.summary-header,
.summary-footer,
.comment-header,
.comment-top,
.comment-user,
.comment-editor-footer,
.bottom-bar,
.bottom-action,
.bottom-icon-action {
  display: flex;
  align-items: center;
}

.author-row,
.summary-footer,
.comment-header,
.comment-top,
.comment-editor-footer,
.bottom-bar {
  justify-content: space-between;
}

.author-row {
  gap: 18rpx;
}

.author-main {
  flex: 1;
  min-width: 0;
  align-items: center;
  gap: 16rpx;
}

.author-avatar-shell {
  width: 88rpx;
  height: 88rpx;
  border-radius: 50%;
  overflow: hidden;
  flex-shrink: 0;
  background: linear-gradient(135deg, #eef1ff 0%, #ffe6ef 100%);
  box-shadow: inset 0 0 0 2rpx rgba(255, 255, 255, 0.9);
}

.author-entry {
  position: relative;
  transition: transform 0.18s ease, opacity 0.18s ease, background-color 0.18s ease;
  -webkit-tap-highlight-color: transparent;
}

.author-avatar,
.avatar-fallback {
  width: 88rpx;
  height: 88rpx;
  border-radius: 50%;
  flex-shrink: 0;
  overflow: hidden;
}

.avatar-fallback {
  display: flex;
  align-items: center;
  justify-content: center;
  background: linear-gradient(135deg, #d9ddff 0%, #ffd7e9 100%);
  color: #3850a8;
  font-size: 34rpx;
  font-weight: 700;
}

.author-meta {
  flex: 1;
  min-width: 0;
  padding-top: 0;
  margin-left: -6rpx;
  padding: 10rpx 12rpx;
  border-radius: 22rpx;
}

.author-name-row {
  flex-wrap: wrap;
  align-items: center;
  gap: 10rpx;
}

.author-name {
  font-size: 28rpx;
  font-weight: 700;
  color: #223662;
  line-height: 1.3;
}

.status-tag {
  padding: 8rpx 18rpx;
  border-radius: 999rpx;
  font-size: 20rpx;
  line-height: 1;
}

.status-tag-top {
  color: #ff9855;
  background: linear-gradient(135deg, rgba(255, 197, 133, 0.28), rgba(255, 232, 206, 0.78));
}

.status-tag-essence {
  color: #ff7d73;
  background: linear-gradient(135deg, rgba(255, 189, 194, 0.28), rgba(255, 227, 229, 0.86));
}

.author-subline {
  gap: 8rpx;
  margin-top: 10rpx;
  flex-wrap: wrap;
}

.forum-dot {
  width: 16rpx;
  height: 16rpx;
  border-radius: 50%;
  border: 3rpx solid #5f7bff;
  box-sizing: border-box;
}

.author-subtext,
.sub-separator {
  font-size: 21rpx;
  color: #7f8bb0;
}

.follow-btn {
  flex-shrink: 0;
  min-width: 132rpx;
  height: 64rpx;
  padding: 0 24rpx;
  border-radius: 999rpx;
  position: relative;
  display: flex;
  align-items: center;
  justify-content: center;
  background: linear-gradient(135deg, #ff8c72 0%, #7a78ff 100%);
  box-shadow: 0 10rpx 22rpx rgba(111, 112, 255, 0.14);
  overflow: hidden;
}

.follow-btn.active {
  background: #f3f6ff;
  box-shadow: inset 0 0 0 1rpx rgba(210, 220, 242, 0.95);
}

.follow-btn.loading {
  opacity: 0.7;
}

.follow-plus,
.follow-text {
  color: #ffffff;
  font-weight: 600;
}

.follow-btn.active .follow-text {
  color: #596b92;
}

.follow-plus {
  font-size: 30rpx;
  line-height: 1;
  transform: translateY(-1rpx);
}

.follow-text {
  font-size: 24rpx;
}

.content-block {
  margin-top: 28rpx;
}

.post-title {
  display: block;
  font-size: 42rpx;
  line-height: 1.28;
  font-weight: 700;
  color: #243869;
  letter-spacing: 0;
}

.post-content {
  display: block;
  margin-top: 20rpx;
  font-size: 30rpx;
  line-height: 54rpx;
  color: #3e4f7b;
}

.cover-image {
  width: 100%;
  height: 378rpx;
  margin-top: 26rpx;
  border-radius: 30rpx;
}

.post-stats {
  padding: 28rpx 24rpx 22rpx;
  border-radius: 32rpx;
  background: linear-gradient(180deg, #ffffff 0%, #f8fbff 100%);
  box-shadow: 0 12rpx 30rpx rgba(58, 78, 142, 0.05);
  border: 1rpx solid rgba(231, 236, 255, 0.92);
}

.post-stats-head {
  display: flex;
  align-items: baseline;
  gap: 14rpx;
}

.post-stats-title {
  font-size: 28rpx;
  font-weight: 700;
  color: #223662;
}

.post-stats-desc {
  flex: 1;
  min-width: 0;
  font-size: 22rpx;
  color: #8d98ba;
}

.post-stats-grid {
  display: grid;
  grid-template-columns: repeat(4, minmax(0, 1fr));
  gap: 12rpx;
  margin-top: 24rpx;
}

.post-stat {
  padding: 20rpx 10rpx 16rpx;
  text-align: center;
  border-radius: 24rpx;
  background: linear-gradient(180deg, rgba(255, 255, 255, 0.98) 0%, rgba(247, 250, 255, 0.94) 100%);
  box-shadow:
    inset 0 0 0 1rpx rgba(237, 241, 255, 0.96),
    0 8rpx 18rpx rgba(79, 102, 173, 0.04);
}

.post-stat-icon {
  width: 68rpx;
  height: 68rpx;
  margin: 0 auto 16rpx;
  border-radius: 22rpx;
  display: flex;
  align-items: center;
  justify-content: center;
  box-shadow:
    inset 0 0 0 1rpx rgba(255, 255, 255, 0.56),
    0 10rpx 20rpx rgba(76, 98, 168, 0.06);
}

.post-stat-glyph {
  font-size: 34rpx;
  line-height: 1;
}

.post-stat-icon-view {
  background: linear-gradient(180deg, rgba(255, 243, 239, 0.98) 0%, rgba(255, 233, 227, 0.92) 100%);
  color: #ff7f73;
}

.post-stat-icon-like {
  background: linear-gradient(180deg, rgba(255, 241, 239, 0.98) 0%, rgba(255, 231, 229, 0.92) 100%);
  color: #ff7f73;
}

.post-stat-icon-comment {
  background: linear-gradient(180deg, rgba(242, 242, 255, 0.98) 0%, rgba(231, 233, 255, 0.92) 100%);
  color: #6f73ff;
}

.post-stat-icon-collect {
  background: linear-gradient(180deg, rgba(255, 248, 237, 0.98) 0%, rgba(255, 239, 214, 0.92) 100%);
  color: #ffb648;
}

.post-stat-value {
  display: block;
  font-size: 30rpx;
  font-weight: 700;
  color: #1f315f;
  line-height: 36rpx;
}

.post-stat-label {
  display: block;
  margin-top: 8rpx;
  font-size: 21rpx;
  color: #7f8bb0;
}

.post-stats-foot {
  display: flex;
  align-items: center;
  gap: 14rpx;
  margin-top: 22rpx;
  padding-top: 20rpx;
  border-top: 1rpx solid rgba(233, 238, 252, 0.9);
}

.post-stats-users {
  display: flex;
  align-items: center;
  padding-left: 8rpx;
}

.stats-user-avatar {
  width: 42rpx;
  height: 42rpx;
  margin-left: -8rpx;
  border-radius: 50%;
  border: 3rpx solid #ffffff;
  display: flex;
  align-items: center;
  justify-content: center;
  overflow: hidden;
  box-sizing: border-box;
  background: linear-gradient(135deg, #eef2ff 0%, #ffe3eb 100%);
}

.stats-user-avatar-one {
  margin-left: 0;
}

.stats-user-avatar-two {
}

.stats-user-avatar-three {
}

.stats-user-image,
.stats-user-fallback {
  width: 100%;
  height: 100%;
  border-radius: 50%;
}

.stats-user-fallback {
  display: flex;
  align-items: center;
  justify-content: center;
  font-size: 18rpx;
  font-weight: 700;
  color: #5b6ea1;
  background: linear-gradient(135deg, #eef2ff 0%, #ffe3eb 100%);
}

.post-stats-foot-text {
  font-size: 22rpx;
  color: #61729b;
}

.comment-card {
  padding: 14rpx 0 18rpx;
  background: #ffffff;
}

.comment-header {
  gap: 16rpx;
  padding-bottom: 14rpx;
  border-bottom: 1rpx solid rgba(232, 236, 245, 0.9);
}

.comment-heading {
  display: flex;
  align-items: center;
}

.comment-title {
  display: block;
  font-size: 32rpx;
  font-weight: 700;
  color: #1f2329;
}

.comment-subtitle {
  display: block;
  margin-top: 10rpx;
  font-size: 22rpx;
  color: #8a96b8;
}

.comment-count {
  flex-shrink: 0;
  padding: 0;
  border-radius: 0;
  font-size: 22rpx;
  color: #8b95a7;
  background: transparent;
}

.comment-editor {
  margin-top: 24rpx;
  padding: 24rpx;
  border-radius: 36rpx;
  background: #ffffff;
  box-shadow: inset 0 0 0 1rpx rgba(232, 237, 255, 0.96);
}

.comment-input {
  width: 100%;
  min-height: 136rpx;
  font-size: 24rpx;
  line-height: 1.8;
  color: #2f426f;
}

.comment-editor-footer {
  margin-top: 18rpx;
}

.editor-count {
  font-size: 20rpx;
  color: #9aa4c0;
}

.submit-comment-btn {
  padding: 14rpx 26rpx;
  border-radius: 999rpx;
  background: linear-gradient(135deg, #ff7f73 0%, #6b76ff 100%);
  color: #ffffff;
  font-size: 22rpx;
  font-weight: 600;
}

.comment-list {
  display: flex;
  flex-direction: column;
  gap: 0;
  margin-top: 12rpx;
}

.comment-item {
  padding: 24rpx 0 22rpx;
  border-bottom: 1rpx solid rgba(236, 239, 244, 0.92);
  transition: background-color 0.2s ease, box-shadow 0.2s ease;
}

.comment-top {
  align-items: flex-start;
}

.comment-item.active {
  background: rgba(15, 23, 42, 0.02);
  box-shadow: none;
}

.comment-item.deleted,
.reply-item.deleted {
  background: transparent;
  box-shadow: none;
}

.comment-user {
  flex: 1;
  min-width: 0;
  gap: 14rpx;
  padding: 0;
  border-radius: 0;
  transition: transform 0.18s ease, opacity 0.18s ease, background-color 0.18s ease;
  -webkit-tap-highlight-color: transparent;
}

.comment-avatar,
.comment-fallback {
  width: 64rpx;
  height: 64rpx;
  border-radius: 50%;
  flex-shrink: 0;
}

.comment-fallback {
  font-size: 26rpx;
}

.comment-user-info {
  flex: 1;
  min-width: 0;
}

.comment-meta-row {
  display: flex;
  align-items: center;
  gap: 10rpx;
  min-width: 0;
  flex-wrap: wrap;
}

.comment-author {
  display: block;
  font-size: 25rpx;
  font-weight: 600;
  color: #1f2329;
}

.comment-time {
  display: block;
  font-size: 20rpx;
  color: #8b95a7;
}

.comment-time-inline {
  display: inline-block;
}

.comment-more {
  flex-shrink: 0;
  min-width: 42rpx;
  text-align: right;
  font-size: 30rpx;
  line-height: 1;
  letter-spacing: 2rpx;
  color: #a5adbb;
}

.comment-delete {
  flex-shrink: 0;
  font-size: 22rpx;
  color: #ff7f73;
}

.comment-delete-inline {
  line-height: 1;
}

.comment-content {
  display: block;
  margin-top: 10rpx;
  padding-left: 78rpx;
  font-size: 24rpx;
  line-height: 1.6;
  color: #1f2329;
}

.comment-content-deleted,
.reply-content-deleted {
  color: #a1a9bd;
}

.comment-actions {
  display: flex;
  justify-content: space-between;
  align-items: center;
  margin-top: 12rpx;
  padding-left: 78rpx;
}

.comment-actions-left {
  display: flex;
  align-items: center;
  gap: 18rpx;
}

.comment-like {
  display: inline-flex;
  align-items: center;
  gap: 8rpx;
  padding: 0;
  border-radius: 0;
  background: transparent;
}

.comment-like.active {
  background: transparent;
}

.comment-like-top {
  flex-shrink: 0;
  gap: 6rpx;
  padding: 0;
  background: transparent;
}

.comment-like-top.active {
  background: transparent;
}

.detail-action-icon {
  line-height: 1;
  transition: transform 0.18s ease, color 0.18s ease;
}

.comment-like-icon {
  font-size: 22rpx;
  color: #a0a8b8;
}

.comment-like-top-icon {
  font-size: 24rpx;
}

.comment-like-text {
  font-size: 18rpx;
  color: #8b95a7;
}

.comment-like-top-text {
  font-size: 20rpx;
  color: #8b95a7;
}

.comment-reply-text {
  font-size: 20rpx;
  color: #8b95a7;
}

.reply-thread {
  margin-top: 12rpx;
  margin-left: 78rpx;
  padding-left: 0;
  border-radius: 0;
  background: transparent;
  box-shadow: none;
  border-left: 0;
}

.reply-pill {
  display: inline-flex;
  align-items: center;
  gap: 8rpx;
  margin-top: 14rpx;
  margin-left: 78rpx;
  padding: 10rpx 18rpx;
  border-radius: 999rpx;
  background: #f7f8fb;
}

.reply-pill-text,
.reply-pill-arrow {
  font-size: 20rpx;
  color: #657186;
}

.reply-thread-body {
  overflow: hidden;
  border-radius: 0;
  background: transparent;
}

.reply-item {
  padding: 14rpx 0 12rpx;
}

.reply-item + .reply-item {
  margin-top: 6rpx;
  border-top: 0;
}

.reply-item.active {
  background: transparent;
}

.reply-item.deleted.active {
  background: transparent;
}

.reply-top,
.reply-user,
.reply-actions {
  display: flex;
  align-items: center;
}

.reply-top,
.reply-actions {
  justify-content: space-between;
}

.reply-user {
  flex: 1;
  min-width: 0;
  gap: 10rpx;
  padding: 0;
  border-radius: 0;
  transition: transform 0.18s ease, opacity 0.18s ease, background-color 0.18s ease;
  -webkit-tap-highlight-color: transparent;
}

.reply-avatar,
.reply-fallback {
  width: 46rpx;
  height: 46rpx;
  border-radius: 50%;
  flex-shrink: 0;
}

.reply-fallback {
  font-size: 22rpx;
}

.reply-user-info {
  flex: 1;
  min-width: 0;
}

.reply-author-row {
  display: flex;
  align-items: center;
  gap: 6rpx;
  min-width: 0;
  flex-wrap: wrap;
}

.reply-author {
  display: block;
  font-size: 22rpx;
  font-weight: 600;
  color: #1f2329;
}

.reply-link-text {
  font-size: 20rpx;
  color: #8b95a7;
}

.reply-target {
  font-size: 22rpx;
  color: #1f2329;
  font-weight: 600;
}

.reply-time {
  display: block;
  font-size: 18rpx;
  color: #a0a8b8;
}

.reply-content {
  display: block;
  margin-top: 8rpx;
  padding-left: 56rpx;
  font-size: 23rpx;
  line-height: 1.58;
  color: #1f2329;
}

.reply-actions {
  justify-content: space-between;
  margin-top: 10rpx;
  padding-left: 56rpx;
}

.reply-expand {
  display: flex;
  align-items: center;
  justify-content: flex-start;
  margin-top: 0;
  padding: 14rpx 0 4rpx 56rpx;
  border-top: 0;
}

.reply-expand-text {
  font-size: 20rpx;
  color: #597ef7;
}

.reply-more {
  margin-top: 2rpx;
}

.comment-like.active .liked-icon,
.bottom-like-action.active .liked-icon {
  color: #ff7f73;
}

.empty-panel,
.empty-card {
  text-align: center;
}

.empty-panel {
  padding: 46rpx 0 12rpx;
}

.empty-shell {
  min-height: calc(100vh - 40rpx);
  display: flex;
  align-items: center;
}

.empty-card {
  width: 100%;
  padding: 48rpx 30rpx;
  background: rgba(255, 255, 255, 0.94);
  border-radius: 30rpx;
  box-shadow: 0 16rpx 40rpx rgba(54, 76, 146, 0.08);
  border: 1rpx solid rgba(227, 233, 255, 0.88);
}

.empty-title {
  display: block;
  font-size: 34rpx;
  font-weight: 700;
  color: #223662;
}

.empty-desc {
  display: block;
  margin-top: 16rpx;
  font-size: 24rpx;
  line-height: 1.7;
  color: #7f8bb0;
}

.empty-btn {
  display: inline-flex;
  align-items: center;
  justify-content: center;
  margin-top: 24rpx;
  padding: 18rpx 34rpx;
  border-radius: 999rpx;
  background: linear-gradient(135deg, #ff7f73 0%, #6b76ff 100%);
  color: #ffffff;
  font-size: 24rpx;
  font-weight: 600;
}

.share-mask {
  position: fixed;
  inset: 0;
  z-index: 80;
  display: flex;
  align-items: flex-end;
  background: rgba(20, 32, 62, 0.32);
}

.share-sheet {
  width: 100%;
  padding: 28rpx 26rpx calc(28rpx + env(safe-area-inset-bottom));
  border-radius: 36rpx 36rpx 0 0;
  background: #ffffff;
  box-shadow: 0 -18rpx 40rpx rgba(54, 76, 146, 0.12);
  box-sizing: border-box;
}

.share-sheet-head,
.share-friend-item,
.share-sheet-foot {
  display: flex;
  align-items: center;
}

.share-sheet-head,
.share-sheet-foot {
  justify-content: space-between;
}

.share-sheet-title,
.share-sheet-subtitle,
.share-friend-name,
.share-friend-desc,
.share-empty-title,
.share-empty-desc {
  display: block;
}

.share-sheet-title {
  font-size: 30rpx;
  font-weight: 700;
  color: #223662;
}

.share-sheet-subtitle {
  margin-top: 10rpx;
  font-size: 22rpx;
  line-height: 1.5;
  color: #7f8bb0;
}

.share-sheet-select-all {
  width: 56rpx;
  min-width: 112rpx;
  height: 56rpx;
  padding: 0 18rpx;
  border-radius: 18rpx;
  display: flex;
  align-items: center;
  justify-content: center;
  background: #f3f6ff;
  color: #5f7097;
  font-size: 22rpx;
  font-weight: 600;
  box-sizing: border-box;
}

.share-sheet-select-all.active {
  background: rgba(107, 118, 255, 0.1);
  color: #5667ef;
}

.share-note-box {
  margin-top: 24rpx;
  height: 78rpx;
  padding: 0 22rpx;
  border-radius: 24rpx;
  display: flex;
  align-items: center;
  background: linear-gradient(180deg, #f8f9ff 0%, #f3f5ff 100%);
  box-shadow: inset 0 0 0 1rpx rgba(225, 231, 255, 0.92);
}

.share-note-input {
  width: 100%;
  font-size: 24rpx;
  color: #233762;
}

.share-note-placeholder {
  color: #99a3bf;
}

.share-friend-scroll {
  max-height: 640rpx;
  margin-top: 22rpx;
}

.share-friend-item {
  gap: 18rpx;
  padding: 18rpx;
  border-radius: 26rpx;
  background: #f7f9ff;
  border: 1rpx solid transparent;
}

.share-friend-item + .share-friend-item {
  margin-top: 14rpx;
}

.share-friend-item.active {
  background: rgba(107, 118, 255, 0.08);
  border-color: rgba(107, 118, 255, 0.18);
}

.share-friend-avatar {
  width: 84rpx;
  height: 84rpx;
  border-radius: 50%;
  flex-shrink: 0;
}

.share-friend-main {
  flex: 1;
  min-width: 0;
}

.share-friend-name {
  font-size: 26rpx;
  font-weight: 700;
  color: #223662;
}

.share-friend-desc {
  margin-top: 8rpx;
  font-size: 20rpx;
  color: #7f8bb0;
}

.share-friend-check {
  width: 34rpx;
  height: 34rpx;
  border-radius: 50%;
  border: 2rpx solid #c4cde3;
  background: #ffffff;
  box-sizing: border-box;
}

.share-friend-check.active {
  border-color: #6b76ff;
  background: radial-gradient(circle at center, #6b76ff 0 42%, #ffffff 46% 100%);
}

.share-empty {
  padding: 80rpx 0 64rpx;
  display: flex;
  flex-direction: column;
  align-items: center;
}

.share-empty-title {
  margin-top: 18rpx;
  font-size: 26rpx;
  color: #556888;
}

.share-empty-desc {
  margin-top: 8rpx;
  font-size: 22rpx;
  color: #8b95b3;
}

.share-sheet-foot {
  gap: 16rpx;
  margin-top: 22rpx;
}

.share-cancel-btn,
.share-submit-btn {
  flex: 1;
  height: 84rpx;
  border-radius: 999rpx;
  display: flex;
  align-items: center;
  justify-content: center;
  font-size: 24rpx;
  font-weight: 600;
}

.share-cancel-btn {
  background: #f3f6ff;
  color: #596b92;
}

.share-submit-btn {
  background: linear-gradient(135deg, #ff7f73 0%, #6b76ff 100%);
  color: #ffffff;
}

.share-submit-btn.disabled {
  background: #cfd6eb;
  color: rgba(255, 255, 255, 0.92);
}

.bottom-safe-space {
  height: 164rpx;
}

.bottom-bar {
  position: fixed;
  left: 0;
  right: 0;
  bottom: 0;
  z-index: 50;
  gap: 16rpx;
  min-height: 120rpx;
  padding: 18rpx 26rpx calc(18rpx + env(safe-area-inset-bottom));
  background: rgba(255, 255, 255, 0.96);
  backdrop-filter: blur(14px);
  box-shadow: 0 -10rpx 28rpx rgba(58, 78, 142, 0.07);
  box-sizing: border-box;
}

.bottom-action {
  flex-shrink: 0;
  flex-direction: column;
  justify-content: center;
  gap: 5rpx;
  min-width: 72rpx;
}

.bottom-share-btn {
  padding: 0;
  margin: 0;
  background: transparent;
  border: 0;
  line-height: 1;
}

.bottom-share-btn::after {
  border: 0;
}

.bottom-share-icon {
  width: 44rpx;
  height: 44rpx;
  display: flex;
  align-items: center;
  justify-content: center;
  transform: translateY(1rpx);
}

.bottom-share-glyph {
  font-size: 30rpx;
  color: #223662;
}

.bottom-action-label {
  font-size: 20rpx;
  color: #52638d;
  line-height: 24rpx;
}

.comment-entry {
  flex: 1;
  min-width: 0;
  height: 72rpx;
  padding: 0 24rpx;
  border-radius: 999rpx;
  display: flex;
  align-items: center;
  background: linear-gradient(180deg, #f8f9ff 0%, #f3f5ff 100%);
  box-shadow: inset 0 0 0 1rpx rgba(225, 231, 255, 0.92);
}

.comment-entry-input {
  width: 100%;
  height: 72rpx;
  font-size: 24rpx;
  color: #233762;
}

.comment-entry-placeholder {
  color: #99a3bf;
}

.bottom-send-btn {
  flex-shrink: 0;
  min-width: 98rpx;
  height: 72rpx;
  padding: 0 24rpx;
  border-radius: 999rpx;
  display: flex;
  align-items: center;
  justify-content: center;
  background: linear-gradient(135deg, #ff7f73 0%, #6b76ff 100%);
  color: #ffffff;
  font-size: 22rpx;
  font-weight: 600;
  box-shadow: 0 10rpx 20rpx rgba(107, 118, 255, 0.14);
}

.bottom-send-btn.disabled {
  background: linear-gradient(135deg, #cfd6eb 0%, #b9c3e3 100%);
  color: rgba(255, 255, 255, 0.92);
  box-shadow: none;
}

.bottom-icon-action {
  flex-shrink: 0;
  gap: 8rpx;
  min-width: 76rpx;
  height: 64rpx;
  display: flex;
  align-items: center;
  justify-content: center;
}

.bottom-big-icon {
  font-size: 34rpx;
  color: #233762;
}

.detail-collection-icon {
  color: transparent;
  -webkit-text-stroke: 1.6rpx #233762;
}

.bottom-icon-action.active .bottom-icon-count {
  color: #223662;
  font-weight: 600;
}

.bottom-icon-count {
  font-size: 24rpx;
  color: #52638d;
  line-height: 28rpx;
}

.bottom-like-action.active .bottom-icon-count {
  color: #ff7f73;
}

.bottom-collect-action.active .collected-icon {
  color: #ffb648;
}

.bottom-collect-action.active .filled-collection {
  -webkit-text-stroke: 0 transparent;
}

.bottom-collect-action.active .bottom-icon-count {
  color: #ffb648;
}

.bottom-icon-action:active .detail-action-icon,
.comment-like:active .detail-action-icon {
  transform: scale(1.08);
}

.author-avatar-shell:active,
.author-meta:active,
.comment-user:active,
.reply-user:active {
  transform: scale(0.98);
  opacity: 0.9;
}

.author-meta:active,
.comment-user:active,
.reply-user:active {
  background: rgba(243, 247, 255, 0.9);
}
</style>
