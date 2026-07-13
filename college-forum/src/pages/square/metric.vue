<template>
  <view class="metric-page">
    <view class="hero-card">
      <view class="hero-top">
        <view>
          <text class="hero-title">{{ pageTitle }}</text>
          <text class="hero-subtitle">{{ pageSubtitle }}</text>
        </view>
        <view class="hero-badge">{{ heroBadge }}</view>
      </view>

      <view v-if="mode === 'forums'" class="hero-tips">
        <text class="hero-tip">板块列表</text>
        <text class="hero-tip">支持继续查看板块帖子</text>
      </view>
      <view v-else-if="mode === 'active'" class="hero-tips">
        <text class="hero-tip">最近 24 小时活跃内容</text>
        <text class="hero-tip">按互动热度综合排序</text>
      </view>
      <view v-else class="hero-tips">
        <text class="hero-tip">帖子列表</text>
        <text class="hero-tip">支持直接进入详情</text>
      </view>
    </view>

    <view v-if="mode === 'forums'" class="forum-list">
      <view
        v-for="forum in activeForums"
        :key="forum.id"
        class="forum-card"
        @click="openForumPosts(forum)"
      >
        <view class="forum-main">
          <view class="forum-icon" :class="{ fallback: !forum.iconUrl && !forum.icon }">
            <image
              v-if="forum.iconUrl || forum.icon"
              :src="forum.iconUrl || forum.icon"
              mode="aspectFill"
              class="forum-icon-image"
            />
            <u-icon v-else name="grid" size="18" color="#4b6bfb"></u-icon>
          </view>
          <view class="forum-info">
            <text class="forum-name">{{ forum.forumName }}</text>
            <text class="forum-desc">{{ forum.description || "查看该板块下的最新内容" }}</text>
          </view>
        </view>
        <view class="forum-side">
          <text class="forum-count">{{ forum.postCount }}</text>
          <text class="forum-count-label">帖子</text>
        </view>
      </view>
    </view>

    <view v-else class="post-list">
      <view
        v-for="post in displayPosts"
        :key="post.id"
        class="post-card"
        @click="goToPostDetail(post.id)"
      >
        <view class="post-top">
          <view class="post-topic-pill">{{ post.forumName || "广场" }}</view>
          <text class="post-time">{{ formatRelativeTime(post.createTime) }}</text>
        </view>
        <text class="post-title">{{ post.title }}</text>
        <text class="post-summary">{{ post.content }}</text>
        <view class="post-meta">
          <text>{{ post.authorName || "匿名同学" }}</text>
          <text>·</text>
          <text>{{ post.likeCount || 0 }} 赞</text>
          <text>·</text>
          <text>{{ post.commentCount || 0 }} 评论</text>
          <text>·</text>
          <text>{{ post.collectCount || 0 }} 收藏</text>
        </view>
      </view>

      <view v-if="!displayPosts.length" class="empty-card">
        <text class="empty-title">{{ emptyTitle }}</text>
        <text class="empty-desc">{{ emptyDesc }}</text>
      </view>
    </view>
  </view>
</template>

<script setup lang="ts">
import {computed, ref} from "vue";
import {onLoad, onPullDownRefresh} from "@dcloudio/uni-app";
import {type ForumItem, forumListApi} from "@/api/forum";
import {type PostItem, postListApi} from "@/api/post";
import {ensureAuthorized} from "@/utils/auth";

type MetricMode = "today" | "forums" | "active" | "forum-posts" | "second-hand";

const mode = ref<MetricMode>("today");
const forumId = ref<string>();
const forumName = ref("");
const forums = ref<ForumItem[]>([]);
const posts = ref<PostItem[]>([]);
const loading = ref(false);

const pageTitle = computed(() => {
  if (mode.value === "forums") return "活跃圈子";
  if (mode.value === "active") return "活跃内容";
  if (mode.value === "second-hand") return "二手上新";
  if (mode.value === "forum-posts") return forumName.value || "板块帖子";
  return "今日新帖";
});

const pageSubtitle = computed(() => {
  if (mode.value === "forums") return "查看当前有内容更新的板块";
  if (mode.value === "active") return "最近 24 小时互动最活跃的帖子都在这里";
  if (mode.value === "second-hand") return "查看今天最新发布的二手与闲置帖子";
  if (mode.value === "forum-posts") return "当前板块下的帖子列表";
  return "展示今天发布的全部帖子，不区分板块";
});

const heroBadge = computed(() => {
  if (mode.value === "forums") return `${activeForums.value.length} 个`;
  return `${displayPosts.value.length} 条`;
});

const activeForums = computed(() => forums.value.filter((item) => (item.postCount || 0) > 0));

const displayPosts = computed(() => posts.value);

const emptyTitle = computed(() => {
  if (mode.value === "active") return "最近还没有特别活跃的内容";
  if (mode.value === "second-hand") return "今天还没有二手上新";
  if (mode.value === "forum-posts") return "当前板块还没有帖子";
  return "今天还没有新帖子";
});

const emptyDesc = computed(() => {
  if (mode.value === "active") return "可以稍后再来看看，或者先去广场浏览最新帖子";
  if (mode.value === "second-hand") return "可以稍后刷新，或者去其他板块看看";
  if (mode.value === "forum-posts") return "可以稍后刷新，或者先去其他板块看看";
  return "可以稍后再来查看，或者继续浏览广场";
});

const formatRelativeTime = (value: string) => {
  if (!value) return "";
  const normalized = value.replace(/-/g, "/").replace("T", " ");
  const date = new Date(normalized);
  if (Number.isNaN(date.getTime())) return value;
  const diff = Date.now() - date.getTime();
  const minute = 60 * 1000;
  const hour = 60 * minute;
  const day = 24 * hour;
  if (diff < hour) return `${Math.max(1, Math.floor(diff / minute))} 分钟前`;
  if (diff < day) return `${Math.max(1, Math.floor(diff / hour))} 小时前`;
  if (diff < day * 7) return `${Math.max(1, Math.floor(diff / day))} 天前`;
  return normalized.slice(0, 16);
};

const loadForums = async () => {
  const res = await forumListApi();
  forums.value = res.data.result || [];
};

const loadPosts = async () => {
  const res = await postListApi({
    pageNum: 1,
    pageSize: 50,
    forumId: mode.value === "forum-posts" ? forumId.value : undefined,
    scene:
      mode.value === "today" || mode.value === "second-hand" || mode.value === "active"
        ? mode.value
        : undefined,
    sort: mode.value === "active" ? "hot" : "latest",
  });
  posts.value = res.data.result?.items || [];
};

const loadData = async () => {
  if (loading.value) return;
  loading.value = true;
  try {
    if (mode.value === "forums") {
      await loadForums();
      return;
    }
    await Promise.all([loadForums(), loadPosts()]);
  } finally {
    loading.value = false;
  }
};

const openForumPosts = (forum: ForumItem) => {
  uni.navigateTo({
    url: `/pages/square/metric?type=forum-posts&forumId=${forum.id}&title=${encodeURIComponent(forum.forumName)}`,
  });
};

const goToPostDetail = (id: string) => {
  uni.navigateTo({ url: `/pages/post/detail?id=${id}` });
};

onLoad((options) => {
  if (!ensureAuthorized()) return;
  const nextType = typeof options?.type === "string" ? options.type : "today";
  if (
    nextType === "forums" ||
    nextType === "active" ||
    nextType === "forum-posts" ||
    nextType === "today" ||
    nextType === "second-hand"
  ) {
    mode.value = nextType;
  }
  forumId.value = options?.forumId ? String(options.forumId) : undefined;
  forumName.value = typeof options?.title === "string" ? decodeURIComponent(options.title) : "";
  uni.setNavigationBarTitle({ title: pageTitle.value });
  void loadData();
});

onPullDownRefresh(() => {
  if (!ensureAuthorized()) {
    uni.stopPullDownRefresh();
    return;
  }
  loadData().finally(() => {
    uni.stopPullDownRefresh();
    uni.showToast({ title: "刷新成功", icon: "success" });
  });
});
</script>

<style lang="scss" scoped>
.metric-page {
  min-height: 100vh;
  padding: 24rpx;
}

.hero-card,
.forum-card,
.post-card,
.empty-card {
  @include section-shell;
}

.hero-card {
  padding: 28rpx;
  margin-bottom: 20rpx;
  background:
    radial-gradient(circle at top right, rgba(255, 255, 255, 0.28), transparent 24%),
    linear-gradient(145deg, rgba(75, 107, 251, 0.96) 0%, rgba(143, 211, 255, 0.88) 100%);
  color: #ffffff;
}

.hero-top,
.forum-card,
.post-top,
.post-meta {
  display: flex;
  align-items: center;
}

.hero-top,
.forum-card,
.post-top {
  justify-content: space-between;
  gap: 16rpx;
}

.hero-title,
.hero-subtitle,
.forum-name,
.forum-desc,
.post-title,
.post-summary {
  display: block;
}

.hero-title {
  font-size: 38rpx;
  font-weight: 700;
}

.hero-subtitle {
  margin-top: 10rpx;
  font-size: 24rpx;
  color: rgba(255, 255, 255, 0.82);
}

.hero-badge {
  min-width: 120rpx;
  padding: 12rpx 20rpx;
  border-radius: 999rpx;
  text-align: center;
  font-size: 24rpx;
  font-weight: 700;
  background: rgba(255, 255, 255, 0.18);
}

.hero-tips {
  display: flex;
  flex-wrap: wrap;
  gap: 12rpx;
  margin-top: 22rpx;
}

.hero-tip {
  padding: 10rpx 16rpx;
  border-radius: 999rpx;
  font-size: 20rpx;
  background: rgba(255, 255, 255, 0.16);
}

.forum-list,
.post-list {
  display: flex;
  flex-direction: column;
  gap: 16rpx;
}

.forum-card,
.post-card,
.empty-card {
  padding: 24rpx;
}

.forum-main {
  display: flex;
  align-items: center;
  gap: 16rpx;
  min-width: 0;
  flex: 1;
}

.forum-icon {
  width: 64rpx;
  height: 64rpx;
  border-radius: 20rpx;
  display: flex;
  align-items: center;
  justify-content: center;
  overflow: hidden;
}

.forum-icon.fallback {
  background: rgba(75, 107, 251, 0.12);
}

.forum-icon-image {
  width: 100%;
  height: 100%;
  display: block;
}

.forum-info {
  min-width: 0;
  flex: 1;
}

.forum-name {
  font-size: 28rpx;
  font-weight: 700;
  color: $uni-text-color;
}

.forum-desc {
  margin-top: 8rpx;
  font-size: 22rpx;
  line-height: 1.6;
  color: $uni-text-color-secondary;
}

.forum-side {
  text-align: right;
  flex-shrink: 0;
}

.forum-count {
  display: block;
  font-size: 34rpx;
  font-weight: 700;
  color: $campus-secondary;
}

.forum-count-label {
  display: block;
  margin-top: 6rpx;
  font-size: 20rpx;
  color: $uni-text-color-tertiary;
}

.filter-strip {
  display: flex;
  flex-wrap: wrap;
  gap: 12rpx;
  margin-bottom: 4rpx;
}

.filter-chip {
  padding: 10rpx 16rpx;
  border-radius: 999rpx;
  font-size: 20rpx;
  color: $campus-secondary;
  background: rgba(75, 107, 251, 0.08);
}

.post-topic-pill {
  padding: 8rpx 16rpx;
  border-radius: 999rpx;
  font-size: 20rpx;
  color: $campus-secondary;
  background: rgba(75, 107, 251, 0.1);
}

.post-time,
.post-meta {
  font-size: 20rpx;
  color: $uni-text-color-tertiary;
}

.post-title {
  margin-top: 14rpx;
  font-size: 30rpx;
  font-weight: 700;
  color: $uni-text-color;
}

.post-summary {
  margin-top: 10rpx;
  font-size: 22rpx;
  line-height: 1.7;
  color: $uni-text-color-secondary;
}

.post-meta {
  gap: 8rpx;
  flex-wrap: wrap;
  margin-top: 16rpx;
}

.empty-card {
  text-align: center;
}

.empty-title {
  display: block;
  font-size: 30rpx;
  font-weight: 700;
  color: $uni-text-color;
}

.empty-desc {
  display: block;
  margin-top: 12rpx;
  font-size: 22rpx;
  line-height: 1.7;
  color: $uni-text-color-secondary;
}
</style>
