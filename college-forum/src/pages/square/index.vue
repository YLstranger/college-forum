<template>
  <view class="square-page">
    <view class="sticky-shell">
      <view class="hero-shell">
        <view class="hero-card">
          <view class="hero-top">
            <view>
              <text class="hero-title">广场</text>
              <text class="hero-subtitle">看看校园里正在发生的新鲜事</text>
            </view>
            <view class="sort-anchor">
              <view class="sort-btn" @click="toggleSortMenu">
                <text class="sort-text">{{ currentSortText }}</text>
              </view>
              <view v-if="showSortPopup" class="sort-dropdown">
                <view
                    v-for="option in sortOptions"
                    :key="option.value"
                    class="sort-dropdown-item"
                    :class="{ selected: sortType === option.value }"
                    @click="handleSortChange(option.value)"
                >
                  <text class="sort-dropdown-text">{{ option.label }}</text>
                  <u-icon v-if="sortType === option.value" name="checkmark" size="16" color="#4b6bfb"></u-icon>
                </view>
              </view>
            </view>
          </view>

          <scroll-view class="category-tabs" scroll-x :scroll-left="scrollLeft" scroll-with-animation>
            <view class="tab-list">
              <view
                  v-for="(tab, index) in tabs"
                  :key="tab.id"
                  class="tab-item"
                  :class="{ active: activeTab === tab.id }"
                  @click="switchTab(tab.id, index)"
              >
                <text class="tab-name">{{ tab.name }}</text>
                <text class="tab-count">{{ tab.count }}</text>
              </view>
            </view>
          </scroll-view>
        </view>
      </view>
    </view>

    <view class="sticky-gap"></view>

    <view class="content-scroll" @click="showSortPopup = false">
      <view class="trend-card">
        <view class="section-head">
          <view>
            <text class="section-title">广场趋势</text>
            <text class="section-subtitle">把当前最活跃的话题和圈子收在一起</text>
          </view>
          <text class="section-tag">实时</text>
        </view>

        <view class="metric-grid">
          <view
              v-for="item in metrics"
              :key="item.label"
              class="metric-card"
              :class="item.tone"
              @click="goToMetric(item.metricType)"
          >
            <view class="metric-top">
              <view class="metric-icon">
                <image :src="item.icon" mode="aspectFit" class="metric-icon-image"></image>
              </view>
              <text class="metric-label">{{ item.label }}</text>
            </view>
            <text class="metric-value">{{ item.value }}</text>
            <text class="metric-note">{{ item.note }}</text>
          </view>
        </view>

        <view class="circle-layout">
          <view class="circle-main">
            <view class="circle-main-top">
              <text class="circle-kicker">热门圈子</text>
              <text class="circle-badge">今日第 1</text>
            </view>
            <view v-if="mainCircle.icon" class="circle-main-icon-shell">
              <image :src="mainCircle.icon" mode="aspectFit" class="circle-main-icon"></image>
            </view>
            <view>
              <text class="circle-main-name">{{ mainCircle.name }}</text>
              <text class="circle-main-meta">{{ mainCircle.meta }}</text>
            </view>
            <view class="circle-flame">
              <image
                v-if="mainCircle.icon"
                :src="mainCircle.icon"
                mode="aspectFit"
                class="circle-flame-icon"
              ></image>
            </view>
          </view>

          <view class="circle-side">
            <view v-for="circle in sideCircles" :key="circle.name" class="circle-side-card">
              <view class="circle-side-icon">
                <image
                  v-if="circle.icon"
                  :src="circle.icon"
                  mode="aspectFit"
                  class="circle-side-icon-image"
                ></image>
                <u-icon v-else :name="circle.fallbackIcon" size="20" color="#7d89a8"></u-icon>
              </view>
              <view class="circle-side-info">
                <text class="circle-side-name">{{ circle.name }}</text>
                <text class="circle-side-meta">{{ circle.meta }}</text>
              </view>
            </view>
          </view>
        </view>
      </view>

      <view class="post-list">
        <view v-for="post in postList" :key="post.id" class="post-card" @click="goToPostDetail(post)">
          <view class="post-author-row">
            <view class="author-block author-entry" @click.stop="goToUserHome(post)">
              <image :src="post.avatar" mode="aspectFill" class="author-avatar"></image>
              <view>
                <text class="author-name">{{ post.author }}</text>
                <text class="author-meta">{{ post.time }} · {{ post.location }}</text>
              </view>
            </view>
            <text class="post-topic">{{ post.topic }}</text>
          </view>

          <text class="post-title">{{ post.title }}</text>
          <text class="post-summary">{{ post.summary }}</text>

          <view class="post-tags">
            <text v-for="tag in post.tags" :key="tag" class="post-tag">#{{ tag }}</text>
          </view>

          <view class="post-footer">
            <text class="post-heat">{{ post.heat }}</text>

            <view class="post-actions">
              <view class="post-action" :class="{ active: post.liked }" @click.stop="handleLike(post)">
                <text
                  class="iconfont post-action-icon"
                  :class="post.liked ? 'icon-likefill liked-icon' : 'icon-like'"
                ></text>
                <text class="post-action-text">{{ post.likes }}</text>
              </view>

              <view class="post-action" @click.stop="handleComment(post)">
                <text class="iconfont post-action-icon icon-comment1"></text>
                <text class="post-action-text">{{ post.comments }}</text>
              </view>

              <view class="post-action" :class="{ active: post.collected }" @click.stop="handleCollect(post)">
                <text
                  class="iconfont post-action-icon collection-iconfont"
                  :class="post.collected ? 'icon-collection_fill collected-icon filled-collection' : 'icon-collection'"
                ></text>
                <text class="post-action-text">{{ post.collects }}</text>
              </view>
            </view>
          </view>
        </view>
      </view>

      <view class="safe-area"></view>
    </view>

    <view class="fab-button" @click="goToPublish">
      <text class="fab-plus">+</text>
    </view>
  </view>
</template>

<script setup lang="ts">
import {computed, reactive, ref} from "vue";
import {onPullDownRefresh, onShow} from "@dcloudio/uni-app";
import {type ForumItem, forumListApi} from "@/api/forum";
import {collectPostApi, likePostApi, type PostItem, postListApi, uncollectPostApi, unlikePostApi,} from "@/api/post";
import {ensureAuthorized} from "@/utils/auth";
import {navigateToUserHome} from "@/utils/user-home";

type SortType = "latest" | "hot" | "essence";
type MetricType = "today" | "forums" | "team";

interface SquareTab {
  id: string;
  forumId?: string;
  name: string;
  count: number;
}

interface MetricCard {
  metricType: MetricType;
  label: string;
  value: string;
  note: string;
  tone: string;
  icon: string;
}

interface CircleCard {
  name: string;
  meta: string;
  icon?: string;
  fallbackIcon: string;
}

interface SquarePostCard {
  id: string;
  authorId?: string;
  author: string;
  username?: string;
  avatar: string;
  time: string;
  location: string;
  topic: string;
  title: string;
  summary: string;
  followed?: boolean;
  tags: string[];
  heat: string;
  comments: number;
  likes: number;
  liked: boolean;
  collects: number;
  collected: boolean;
}

const DEFAULT_AVATAR_COLORS = [
  ["6aa9ff", "ffffff"],
  ["ff9c7f", "ffffff"],
  ["70ddb3", "ffffff"],
  ["c08fff", "ffffff"],
  ["ffbd58", "ffffff"],
];

const sortOptions: Array<{ value: SortType; label: string }> = [
  { value: "latest", label: "最新发布" },
  { value: "hot", label: "热度优先" },
  { value: "essence", label: "只看精华" },
];

const forums = ref<ForumItem[]>([]);
const rawPosts = ref<PostItem[]>([]);
const sortType = ref<SortType>("latest");
const activeTab = ref("all");
const showSortPopup = ref(false);
const scrollLeft = ref(0);
const loading = ref(false);
const interactionLoadingMap = reactive<Record<string, boolean>>({});

const formatCompactNumber = (value: number) => {
  if (value >= 1000) {
    return `${(value / 1000).toFixed(1).replace(/\\.0$/, "")}k`;
  }
  return String(value);
};

const formatRelativeTime = (value: string) => {
  if (!value) return "";
  const normalized = value.replace(/-/g, "/").replace("T", " ");
  const date = new Date(normalized);
  if (Number.isNaN(date.getTime())) {
    return value;
  }
  const diff = Date.now() - date.getTime();
  const minute = 60 * 1000;
  const hour = 60 * minute;
  const day = 24 * hour;
  if (diff < hour) {
    return `${Math.max(1, Math.floor(diff / minute))} 分钟前`;
  }
  if (diff < day) {
    return `${Math.max(1, Math.floor(diff / hour))} 小时前`;
  }
  if (diff < day * 7) {
    return `${Math.max(1, Math.floor(diff / day))} 天前`;
  }
  return normalized.slice(0, 16);
};

const buildAvatarPlaceholder = (name: string) => {
  const seed = Array.from(name || "U").reduce((total, char) => total + char.charCodeAt(0), 0);
  const [bgColor, textColor] = DEFAULT_AVATAR_COLORS[seed % DEFAULT_AVATAR_COLORS.length];
  const initial = encodeURIComponent((name || "U").slice(0, 1).toUpperCase());
  return `https://via.placeholder.com/80x80/${bgColor}/${textColor}?text=${initial}`;
};

const currentSortText = computed(() => {
  return sortOptions.find((item) => item.value === sortType.value)?.label ?? "最新发布";
});

const resolveForumIcon = (forum?: ForumItem | null) => {
  if (!forum) return "";
  return forum.iconUrl || forum.icon || "";
};

const totalPostCount = computed(() => forums.value.reduce((sum, item) => sum + (item.postCount || 0), 0));

const tabs = computed<SquareTab[]>(() => [
  {
    id: "all",
    name: "全部",
    count: totalPostCount.value,
  },
  ...forums.value.map((forum) => ({
    id: String(forum.id),
    forumId: forum.id,
    name: forum.forumName,
    count: forum.postCount || 0,
  })),
]);

const metrics = computed<MetricCard[]>(() => {
  const todayPostCount = totalPostCount.value;
  const activeForumCount = forums.value.filter((item) => (item.postCount || 0) > 0).length;
  const teamCount = rawPosts.value.filter((item) => {
    const source = `${item.title} ${item.content} ${item.forumName}`.toLowerCase();
    return ["组队", "搭子", "出游", "周末", "拼", "队友"].some((keyword) => source.includes(keyword));
  }).length;

  return [
    {
      metricType: "today",
      label: "今日发帖",
      value: String(todayPostCount),
      note: "今天新帖",
      tone: "coral",
      icon: "/static/square/today_posts.png",
    },
    {
      metricType: "forums",
      label: "活跃圈子",
      value: String(activeForumCount),
      note: "热门板块",
      tone: "blue",
      icon: "/static/square/active_forums.png",
    },
    {
      metricType: "team",
      label: "组队中",
      value: String(teamCount),
      note: "搭子组队",
      tone: "green",
      icon: "/static/square/active_teams.png",
    },
  ];
});

const rankedForums = computed(() => [...forums.value].sort((a, b) => (b.postCount || 0) - (a.postCount || 0)));

const mainCircle = computed(() => {
  const item = rankedForums.value[0];
  return {
    name: item?.forumName || "热门圈子",
    meta: item ? `${formatCompactNumber(item.postCount || 0)} 帖子活跃` : "等待内容加入",
    icon: resolveForumIcon(item),
  };
});

const sideCircles = computed<CircleCard[]>(() => {
  const fallback: CircleCard[] = [
    { name: "推荐板块", meta: "更多内容持续更新", fallbackIcon: "shopping-bag" },
    { name: "校园动态", meta: "查看最近讨论趋势", fallbackIcon: "map" },
  ];
  const rankedCircleCards: CircleCard[] = rankedForums.value
      .slice(1, 3)
      .map((item, index) => ({
        name: item.forumName,
        meta: `${formatCompactNumber(item.postCount || 0)} 帖子`,
        icon: resolveForumIcon(item) || undefined,
        fallbackIcon: index % 2 === 0 ? "shopping-bag" : "map",
      }));

  return rankedCircleCards.concat(fallback).slice(0, 2);
});

const postList = computed<SquarePostCard[]>(() =>
    rawPosts.value.map((post) => ({
      id: post.id,
      authorId: post.authorId,
      author: post.authorName || "匿名同学",
      username: post.authorName || "匿名同学",
      avatar: post.authorAvatarUrl || post.authorAvatar || buildAvatarPlaceholder(post.authorName),
      time: formatRelativeTime(post.createTime),
      location: post.forumName || "校园论坛",
      topic: post.forumName || "话题",
      title: post.title,
      summary: post.content,
      followed: Boolean(post.authorFollowed),
      tags: [post.forumName, post.isEssence ? "精华" : "", post.isTop ? "置顶" : ""].filter(Boolean) as string[],
      heat: `浏览 ${post.viewCount || 0}`,
      comments: post.commentCount || 0,
      likes: post.likeCount || 0,
      liked: Boolean(post.liked),
      collects: post.collectCount || 0,
      collected: Boolean(post.collected),
    })),
);

const loadForums = async () => {
  const res = await forumListApi();
  forums.value = res.data.result || [];
};

const loadPosts = async () => {
  const currentTab = tabs.value.find((item) => item.id === activeTab.value);
  const res = await postListApi({
    pageNum: 1,
    pageSize: 50,
    forumId: currentTab?.forumId ? String(currentTab.forumId) : undefined,
    sort: sortType.value,
  });
  rawPosts.value = res.data.result?.items || [];
};

const loadSquareData = async () => {
  if (loading.value) return;
  loading.value = true;
  try {
    await loadForums();
    await loadPosts();
  } finally {
    loading.value = false;
  }
};

const updatePostState = (id: string, updater: (post: PostItem) => PostItem) => {
  rawPosts.value = rawPosts.value.map((post) => (post.id === id ? updater(post) : post));
};

const isInteractionLoading = (type: "like" | "collect", id: string) => {
  return interactionLoadingMap[`${type}-${id}`] === true;
};

const toggleSortMenu = () => {
  showSortPopup.value = !showSortPopup.value;
};

const handleSortChange = async (value: SortType) => {
  if (sortType.value === value) {
    showSortPopup.value = false;
    return;
  }
  sortType.value = value;
  showSortPopup.value = false;
  await loadPosts();
};

const switchTab = async (tabId: string, index: number) => {
  activeTab.value = tabId;
  scrollLeft.value = Math.max(index * 108 - 60, 0);
  showSortPopup.value = false;
  await loadPosts();
};

const goToMetric = (metricType: MetricType) => {
  uni.navigateTo({ url: `/pages/square/metric?type=${metricType}` });
};

const goToPublish = () => {
  showSortPopup.value = false;
  uni.navigateTo({ url: "/pages/publish/index" });
};

const goToPostDetail = (item: { id: string }) => {
  uni.navigateTo({ url: `/pages/post/detail?id=${item.id}` });
};

const goToUserHome = (item: SquarePostCard) => {
  navigateToUserHome({ userId: item.authorId });
};

const handleComment = (item: { id: string }) => {
  uni.navigateTo({ url: `/pages/post/detail?id=${item.id}&comment=1` });
};

const handleLike = async (item: { id: string; liked: boolean }) => {
  if (!ensureAuthorized() || isInteractionLoading("like", item.id)) return;
  const loadingKey = `like-${item.id}`;
  const nextLiked = !item.liked;
  interactionLoadingMap[loadingKey] = true;
  try {
    if (nextLiked) {
      await likePostApi(item.id);
    } else {
      await unlikePostApi(item.id);
    }
    updatePostState(item.id, (post) => ({
      ...post,
      liked: nextLiked,
      likeCount: Math.max((post.likeCount || 0) + (nextLiked ? 1 : -1), 0),
    }));
  } finally {
    interactionLoadingMap[loadingKey] = false;
  }
};

const handleCollect = async (item: { id: string; collected: boolean }) => {
  if (!ensureAuthorized() || isInteractionLoading("collect", item.id)) return;
  const loadingKey = `collect-${item.id}`;
  const nextCollected = !item.collected;
  interactionLoadingMap[loadingKey] = true;
  try {
    if (nextCollected) {
      await collectPostApi(item.id);
    } else {
      await uncollectPostApi(item.id);
    }
    updatePostState(item.id, (post) => ({
      ...post,
      collected: nextCollected,
      collectCount: Math.max((post.collectCount || 0) + (nextCollected ? 1 : -1), 0),
    }));
  } finally {
    interactionLoadingMap[loadingKey] = false;
  }
};

onShow(() => {
  if (!ensureAuthorized()) return;
  void loadSquareData();
});

onPullDownRefresh(() => {
  if (!ensureAuthorized()) {
    uni.stopPullDownRefresh();
    return;
  }
  loadSquareData().finally(() => {
    uni.stopPullDownRefresh();
    uni.showToast({ title: "刷新成功", icon: "success" });
  });
});
</script>

<style lang="scss" scoped>
.square-page {
  min-height: 100vh;
  background: radial-gradient(circle at top left, rgba(188, 221, 255, 0.82), transparent 30%),
  radial-gradient(circle at top right, rgba(255, 234, 196, 0.72), transparent 28%),
  linear-gradient(180deg, #f7f9ff 0%, #f5f7ff 52%, #f9fbff 100%);
}

.sticky-shell {
  position: sticky;
  top: 18rpx;
  z-index: 40;
  padding: 18rpx 24rpx 0;
}

.sticky-gap {
  height: 14rpx;
}

.content-scroll {
  min-height: 100vh;
  padding: 0 24rpx 0;
  box-sizing: border-box;
}

.hero-shell,
.trend-card,
.post-card {
  border-radius: 30rpx;
  background: rgba(255, 255, 255, 0.9);
  box-shadow: 0 18rpx 36rpx rgba(69, 86, 146, 0.1);
  backdrop-filter: blur(12px);
}

.hero-shell {
  padding: 22rpx 22rpx 24rpx;
}

.hero-card {
  width: 100%;
}

.hero-top,
.section-head,
.metric-top,
.circle-main-top,
.post-author-row,
.post-footer,
.post-actions {
  display: flex;
  align-items: center;
  justify-content: space-between;
}

.hero-top {
  align-items: flex-start;
  gap: 20rpx;
}

.hero-title {
  display: block;
  font-size: 40rpx;
  font-weight: 700;
  color: #223158;
}

.hero-subtitle {
  display: block;
  margin-top: 8rpx;
  font-size: 21rpx;
  line-height: 1.5;
  color: #7d89a8;
}

.sort-anchor {
  position: relative;
  flex-shrink: 0;
}

.sort-btn {
  min-width: 160rpx;
  height: 68rpx;
  padding: 0 22rpx;
  border-radius: 34rpx;
  display: flex;
  align-items: center;
  justify-content: center;
  background: rgba(255, 255, 255, 0.94);
  border: 2rpx solid rgba(131, 154, 255, 0.14);
}

.sort-text {
  font-size: 22rpx;
  color: #5a73ff;
}

.sort-dropdown {
  position: absolute;
  right: 0;
  top: calc(100% + 12rpx);
  width: 212rpx;
  padding: 10rpx;
  border-radius: 20rpx;
  background: rgba(255, 255, 255, 0.98);
  box-shadow: 0 18rpx 40rpx rgba(69, 86, 146, 0.12);
  z-index: 50;
}

.sort-dropdown-item {
  display: flex;
  align-items: center;
  justify-content: space-between;
  padding: 14rpx;
  border-radius: 16rpx;
}

.sort-dropdown-item.selected {
  background: rgba(90, 115, 255, 0.08);
}

.sort-dropdown-text {
  font-size: 20rpx;
  color: #49577e;
}

.category-tabs {
  margin-top: 18rpx;
  white-space: nowrap;
}

.tab-list {
  display: inline-flex;
  gap: 14rpx;
}

.tab-item {
  min-width: 128rpx;
  padding: 18rpx 20rpx 16rpx;
  border-radius: 22rpx;
  background: linear-gradient(180deg, rgba(247, 249, 255, 0.96), rgba(239, 243, 255, 0.98));
}

.tab-item.active {
  background: linear-gradient(135deg, #ff7f73 0%, #ff9c7f 100%);
  box-shadow: 0 16rpx 28rpx rgba(255, 127, 115, 0.28);
}

.tab-name,
.tab-count {
  display: block;
}

.tab-name {
  font-size: 24rpx;
  font-weight: 700;
  color: #223158;
}

.tab-count {
  margin-top: 8rpx;
  font-size: 20rpx;
  color: #7d89a8;
}

.tab-item.active .tab-name,
.tab-item.active .tab-count {
  color: #ffffff;
}

.trend-card {
  margin-top: -8rpx;
  margin-bottom: 18rpx;
  padding: 22rpx;
}

.section-title {
  display: block;
  font-size: 34rpx;
  font-weight: 700;
  color: #223158;
}

.section-subtitle {
  display: block;
  margin-top: 8rpx;
  font-size: 21rpx;
  color: #7d89a8;
}

.section-tag {
  padding: 8rpx 16rpx;
  border-radius: 999rpx;
  font-size: 20rpx;
  color: #6a7cff;
  background: rgba(106, 124, 255, 0.1);
}

.metric-grid {
  margin-top: 18rpx;
  display: grid;
  grid-template-columns: repeat(3, minmax(0, 1fr));
  gap: 12rpx;
}

.metric-card {
  padding: 18rpx 18rpx 18rpx;
  border-radius: 20rpx;
  background: rgba(255, 255, 255, 0.92);
  box-shadow: inset 0 6rpx 0 rgba(255, 255, 255, 0.7), 0 12rpx 26rpx rgba(78, 94, 156, 0.08);
}

.metric-card.coral {
  border-top: 6rpx solid #ff8b73;
}

.metric-card.blue {
  border-top: 6rpx solid #5875ff;
}

.metric-card.green {
  border-top: 6rpx solid #41ce99;
}

.metric-label {
  margin-left: 10rpx;
  font-size: 22rpx;
  font-weight: 700;
  color: #41527c;
  flex: 1;
  min-width: 0;
}

.metric-icon {
  width: 50rpx;
  height: 50rpx;
  border-radius: 14rpx;
  display: flex;
  align-items: center;
  justify-content: center;
}

.metric-icon-image {
  width: 34rpx;
  height: 34rpx;
  display: block;
}

.metric-value {
  display: block;
  margin-top: 18rpx;
  font-size: 40rpx;
  line-height: 1;
  font-weight: 700;
  color: #223158;
}

.metric-note {
  display: block;
  margin-top: 12rpx;
  font-size: 19rpx;
  line-height: 1.5;
  color: #7d89a8;
}

.circle-layout {
  margin-top: 16rpx;
  display: grid;
  grid-template-columns: 1.2fr 1fr;
  gap: 12rpx;
}

.circle-main {
  position: relative;
  min-height: 220rpx;
  padding: 22rpx 22rpx;
  border-radius: 22rpx;
  overflow: hidden;
  background: linear-gradient(135deg, #4866f6 0%, #77c0ff 100%);
  box-shadow: 0 18rpx 34rpx rgba(72, 102, 246, 0.24);
}

.circle-main-icon-shell {
  display: none;
}

.circle-main-icon {
  width: 0;
  height: 0;
  display: block;
}

.circle-kicker {
  font-size: 20rpx;
  color: rgba(255, 255, 255, 0.86);
}

.circle-badge {
  padding: 8rpx 14rpx;
  border-radius: 999rpx;
  font-size: 18rpx;
  color: #ffffff;
  background: rgba(255, 255, 255, 0.16);
}

.circle-main-name {
  display: block;
  margin-top: 94rpx;
  font-size: 36rpx;
  font-weight: 700;
  color: #ffffff;
}

.circle-main-meta {
  display: block;
  margin-top: 10rpx;
  font-size: 19rpx;
  color: rgba(255, 255, 255, 0.84);
}

.circle-flame {
  position: absolute;
  right: 18rpx;
  bottom: 16rpx;
  width: 92rpx;
  height: 92rpx;
  display: flex;
  align-items: center;
  justify-content: center;
  transform: rotate(16deg);
}

.circle-flame-icon {
  width: 70rpx;
  height: 70rpx;
  display: block;
  opacity: 0.92;
}

.circle-side {
  display: grid;
  grid-template-rows: repeat(2, minmax(0, 1fr));
  gap: 12rpx;
}

.circle-side-card {
  padding: 18rpx 18rpx;
  border-radius: 22rpx;
  display: flex;
  align-items: center;
  gap: 16rpx;
  background: linear-gradient(180deg, rgba(255, 255, 255, 0.96), rgba(247, 249, 255, 0.92));
  box-shadow: inset 0 0 0 1rpx rgba(225, 231, 255, 0.74);
}

.circle-side-icon {
  width: 64rpx;
  height: 64rpx;
  border-radius: 20rpx;
  display: flex;
  align-items: center;
  justify-content: center;
  flex-shrink: 0;
}

.circle-side-icon-image {
  width: 42rpx;
  height: 42rpx;
  display: block;
}

.circle-side-info {
  min-width: 0;
}

.circle-side-name {
  display: block;
  font-size: 22rpx;
  font-weight: 700;
  color: #223158;
}

.circle-side-meta {
  display: block;
  margin-top: 6rpx;
  font-size: 19rpx;
  color: #7d89a8;
}

.post-list {
  display: flex;
  flex-direction: column;
  gap: 16rpx;
}

.post-card {
  padding: 24rpx 22rpx 22rpx;
}

.author-block,
.post-tags,
.post-action {
  display: flex;
  align-items: center;
}

.author-block {
  gap: 14rpx;
}

.author-entry {
  flex: 1;
  min-width: 0;
}

.author-avatar {
  width: 60rpx;
  height: 60rpx;
  border-radius: 50%;
}

.author-name {
  display: block;
  font-size: 24rpx;
  font-weight: 700;
  color: #223158;
}

.author-meta {
  display: block;
  margin-top: 6rpx;
  font-size: 20rpx;
  color: #7d89a8;
}

.post-topic {
  padding: 10rpx 16rpx;
  border-radius: 999rpx;
  font-size: 20rpx;
  color: #43c891;
  background: rgba(67, 200, 145, 0.12);
}

.post-title {
  display: block;
  margin-top: 16rpx;
  font-size: 28rpx;
  line-height: 1.28;
  font-weight: 700;
  color: #223158;
}

.post-summary {
  display: block;
  margin-top: 10rpx;
  font-size: 22rpx;
  line-height: 1.72;
  color: #5b6786;
}

.post-tags {
  gap: 12rpx;
  flex-wrap: wrap;
  margin-top: 18rpx;
}

.post-tag {
  padding: 8rpx 14rpx;
  border-radius: 999rpx;
  font-size: 20rpx;
  color: #6a7cff;
  background: rgba(106, 124, 255, 0.09);
}

.post-footer {
  margin-top: 20rpx;
  gap: 16rpx;
}

.post-heat {
  padding: 10rpx 16rpx;
  border-radius: 999rpx;
  font-size: 20rpx;
  color: #ff7f73;
  background: rgba(255, 127, 115, 0.1);
  flex-shrink: 0;
}

.post-actions {
  gap: 24rpx;
  margin-left: auto;
}

.post-action {
  gap: 6rpx;
  min-width: auto;
  justify-content: flex-end;
}

.post-action-icon {
  font-size: 32rpx;
  line-height: 1;
  color: #97a0b8;
  transition: transform 0.18s ease, color 0.18s ease;
}

.collection-iconfont {
  font-size: 31rpx;
  color: transparent;
  -webkit-text-stroke: 1.5rpx #97a0b8;
}

.post-action-text {
  font-size: 20rpx;
  color: #7d89a8;
  transition: color 0.18s ease;
}

.post-action.active .post-action-text {
  color: #5e6887;
  font-weight: 600;
}

.post-action.active .liked-icon {
  color: #ff7f73;
}

.post-action.active .collected-icon {
  color: #ffb648;
}

.post-action.active .filled-collection {
  -webkit-text-stroke: 0 transparent;
}

.post-action:active .post-action-icon {
  transform: scale(1.08);
}

.fab-button {
  position: fixed;
  right: 22rpx;
  bottom: 112rpx;
  z-index: 32;
  width: 96rpx;
  height: 96rpx;
  border-radius: 50%;
  display: flex;
  align-items: center;
  justify-content: center;
  background: linear-gradient(135deg, #ff7f73 0%, #ff9c7f 100%);
  box-shadow: 0 18rpx 34rpx rgba(255, 127, 115, 0.32);
}

.fab-plus {
  font-size: 56rpx;
  line-height: 1;
  font-weight: 500;
  color: #ffffff;
  transform: translateY(-2rpx);
}

.safe-area {
  height: 168rpx;
}
</style>
