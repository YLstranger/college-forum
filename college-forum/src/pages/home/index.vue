<template>
  <page-meta
    page-style="background: radial-gradient(circle at top left, rgba(143, 211, 255, 0.36), transparent 28%), radial-gradient(circle at top right, rgba(255, 214, 140, 0.24), transparent 24%), linear-gradient(180deg, #f7f8ff 0%, #eef3ff 50%, #f8fbff 100%);"
  ></page-meta>
  <view class="home-page">
    <view class="scroll-content">
      <view class="hero-shell">
        <view class="hero-panel">
          <view class="hero-top">
            <view>
              <text class="hero-greeting">校园论坛</text>
              <text class="hero-caption">把课程、活动、二手和校园日常都放进同一个热闹社区里。</text>
            </view>
            <view class="hero-weather">
              <text class="weather-label">晴 · 24°</text>
              <text class="weather-campus">校园今日</text>
            </view>
          </view>

          <view class="search-box" @click="goToSearch">
            <text class="iconfont icon-search"></text>
            <text class="search-placeholder">搜索帖子 / 社团 / 二手 / 同学</text>
          </view>

          <view class="hero-stats">
            <view v-for="item in heroStats" :key="item.label" class="stat-card" @click="handleStatClick(item.key)">
              <text class="stat-value">{{ item.value }}</text>
              <text class="stat-label">{{ item.label }}</text>
            </view>
          </view>
        </view>
      </view>

      <view class="section-card feature-section">
        <view class="section-heading">
          <view>
            <text class="section-title">校园捷径</text>
          </view>
        </view>

        <view class="feature-grid">
          <view v-for="item in quickForums" :key="item.id" class="feature-item" @click="handleGridClick(item)">
            <view class="feature-icon" :style="{ background: item.gradient }">
              <image
                v-if="item.iconUrl || item.icon"
                :src="item.iconUrl || item.icon"
                mode="aspectFill"
                class="feature-icon-image"
              />
              <text v-else class="iconfont icon-grid-fill"></text>
            </view>
            <text class="feature-name">{{ item.name }}</text>
          </view>
        </view>

        <view v-if="!quickForums.length" class="feature-empty">
          <text class="feature-empty-text">当前还没有可展示的板块</text>
        </view>
      </view>

      <view class="section-card spotlight-section">
        <view class="section-heading">
          <view>
            <text class="section-title">今天校园很热闹</text>
            <text class="section-subtitle">活动、讲座和社团招新都在发声</text>
          </view>
          <text class="section-action" @click="goToHotList">全部</text>
        </view>

        <scroll-view class="spotlight-scroll" scroll-x="true" show-scrollbar="false">
          <view class="spotlight-row">
            <view
              v-for="item in bannerList"
              :key="item.title"
              class="spotlight-card"
              :style="{ background: item.gradient }"
              @click="handleBannerClick(item)"
            >
              <text class="spotlight-tag">{{ item.tag }}</text>
              <text class="spotlight-title">{{ item.title }}</text>
              <text class="spotlight-desc">{{ item.desc }}</text>
              <text class="spotlight-meta">{{ item.time }}</text>
            </view>
          </view>
        </scroll-view>
      </view>

      <view class="section-card agenda-section">
        <view class="section-heading">
          <view>
            <text class="section-title">校内灵感墙</text>
            <text class="section-subtitle">从图书馆抢座到春招经验，最近大家都在聊</text>
          </view>
        </view>

        <view class="agenda-list">
          <view v-for="item in liveTopics" :key="item.title" class="agenda-item">
            <view class="agenda-dot" :style="{ background: item.color }"></view>
            <view class="agenda-content">
              <text class="agenda-title">{{ item.title }}</text>
              <text class="agenda-desc">{{ item.desc }}</text>
            </view>
            <text class="agenda-heat">{{ item.heat }}</text>
          </view>
        </view>
      </view>

      <view class="section-card hot-section">
        <view class="section-heading">
          <text class="section-title">全站热榜</text>
          <text class="section-action" @click="goToHotList">更多</text>
        </view>

        <view class="hot-list">
          <view v-for="(item, index) in hotList" :key="item.id" class="hot-item">
            <view class="hot-rank-badge">
              <view class="hot-rank" :class="getRankClass(index)">{{ index + 1 }}</view>
            </view>
            <view class="hot-card-wrap">
              <PostCard
                :item="item"
                chip-tone="blue"
                :time-text="formatPostTime(item.createTime)"
                @click="goToPostDetail(item)"
              />
            </view>
          </view>
        </view>

        <view v-if="!hotList.length" class="feature-empty">
          <text class="feature-empty-text">当前还没有热榜内容</text>
        </view>
      </view>

      <view class="safe-area"></view>
    </view>
  </view>
</template>

<script setup lang="ts">
import {computed, ref} from "vue";
import {onShow} from "@dcloudio/uni-app";
import {ensureAuthorized} from "@/utils/auth";
import {type ForumItem, forumListApi} from "@/api/forum";
import {type HomeMetrics, homeMetricsApi} from "@/api/home";
import {type PostItem, postListApi} from "@/api/post";
import PostCard from "@/components/PostCard.vue"

type QuickForumItem = {
  id: string;
  forumId: string;
  name: string;
  icon?: string;
  iconUrl?: string;
  gradient: string;
};

type HomeStatKey = "today" | "active" | "second-hand";

type SpotlightItem = {
  title: string;
  tag: string;
  desc: string;
  time: string;
  gradient: string;
};

type LiveTopicItem = {
  title: string;
  desc: string;
  heat: string;
  color: string;
};

const metrics = ref<HomeMetrics>({
  todayPostCount: 0,
  campusHotCount: 0,
  secondHandNewCount: 0,
});

const heroStats = computed<{ key: HomeStatKey; label: string; value: string }[]>(() => [
  { key: "today", label: "今日新帖", value: `${metrics.value.todayPostCount}` },
  { key: "active", label: "校园热聊", value: `${metrics.value.campusHotCount}` },
  { key: "second-hand", label: "二手上新", value: `${metrics.value.secondHandNewCount}` },
]);

const forums = ref<ForumItem[]>([]);
const hotList = ref<PostItem[]>([]);
const forumLoading = ref(false);

const featureGradients = [
  "linear-gradient(135deg, #ff6f61 0%, #ff9c7f 100%)",
  "linear-gradient(135deg, #4b6bfb 0%, #7d9bff 100%)",
  "linear-gradient(135deg, #3ccf91 0%, #6ce0b4 100%)",
  "linear-gradient(135deg, #ffca57 0%, #ffd97e 100%)",
  "linear-gradient(135deg, #ff8a95 0%, #ffc3a8 100%)",
  "linear-gradient(135deg, #5ed3b6 0%, #8ee3ce 100%)",
  "linear-gradient(135deg, #6177ff 0%, #9aa9ff 100%)",
  "linear-gradient(135deg, #ff8e62 0%, #ffbd73 100%)",
];

const bannerList = ref<SpotlightItem[]>([
  {
    title: "草坪音乐会",
    tag: "今晚见",
    desc: "操场西侧，带上你的歌单和朋友一起放松。",
    time: "19:30 开始",
    gradient: "linear-gradient(135deg, #4b6bfb 0%, #8fd3ff 100%)",
  },
  {
    title: "春招简历门诊",
    tag: "就业中心",
    desc: "学长学姐现场改简历，限额预约。",
    time: "周五 14:00",
    gradient: "linear-gradient(135deg, #ff6f61 0%, #ffca57 100%)",
  },
  {
    title: "社团开放日",
    tag: "热门",
    desc: "摄影、戏剧、桌游和机器人都在招新。",
    time: "本周持续",
    gradient: "linear-gradient(135deg, #3ccf91 0%, #75e0b8 100%)",
  },
]);

const liveTopics = ref<LiveTopicItem[]>([
  {
    title: "图书馆三层座位实测",
    desc: "哪些区域最安静，几点最容易抢到座。",
    heat: "热度 92",
    color: "#4b6bfb",
  },
  {
    title: "周末去露营和骑行吗",
    desc: "一车四人，还差两位摄影搭子。",
    heat: "组队中",
    color: "#3ccf91",
  },
  {
    title: "春招投递时间线整理",
    desc: "笔试、面试和 offer 节点都汇总好了。",
    heat: "收藏多",
    color: "#ffca57",
  },
]);

const quickForums = computed<QuickForumItem[]>(() =>
  forums.value.slice(0, 8).map((item, index) => ({
    id: item.id,
    forumId: item.id,
    name: item.forumName,
    icon: item.icon,
    iconUrl: item.iconUrl,
    gradient: featureGradients[index % featureGradients.length],
  })),
);

const getRankClass = (index: number) => {
  if (index === 0) return "rank-first";
  if (index === 1) return "rank-second";
  if (index === 2) return "rank-third";
  return "";
};

const formatPostTime = (value?: string) => {
  if (!value) return "";
  const date = new Date(value.replace(/-/g, "/"));
  if (Number.isNaN(date.getTime())) return value;
  const now = new Date();
  if (date.getFullYear() === now.getFullYear()) {
    return `${date.getMonth() + 1}/${date.getDate()}`;
  }
  return `${date.getFullYear()}/${date.getMonth() + 1}/${date.getDate()}`;
};

const loadForums = async () => {
  if (forumLoading.value) return;
  forumLoading.value = true;
  try {
    const res = await forumListApi();
    forums.value = res.data.result || [];
  } finally {
    forumLoading.value = false;
  }
};

const loadMetrics = async () => {
  const res = await homeMetricsApi();
  metrics.value = res.data.result || {
    todayPostCount: 0,
    campusHotCount: 0,
    secondHandNewCount: 0,
  };
};

const loadHotList = async () => {
  const res = await postListApi({ pageNum: 1, pageSize: 4, sort: "hot" });
  hotList.value = res.data.result.items || [];
};

const goToSearch = () => {
  uni.navigateTo({ url: "/pages/search/index" });
};

const goToHotList = () => {
  uni.navigateTo({ url: "/pages/hot/index" });
};

const goToPostDetail = (item: { id: string }) => {
  uni.navigateTo({ url: `/pages/post/detail?id=${item.id}` });
};

const handleBannerClick = (item: SpotlightItem) => {
  uni.showToast({ title: item.title, icon: "none" });
};

const handleGridClick = (item: QuickForumItem) => {
  uni.navigateTo({
    url: `/pages/square/metric?type=forum-posts&forumId=${item.forumId}&title=${encodeURIComponent(item.name)}`,
  });
};

const handleStatClick = (key: HomeStatKey) => {
  uni.navigateTo({
    url: `/pages/square/metric?type=${key}`,
  });
};

onShow(() => {
  if (!ensureAuthorized()) return;
  void Promise.all([loadForums(), loadMetrics(), loadHotList()]);
});
</script>

<style lang="scss" scoped>
.home-page {
  min-height: 100vh;
  background:
    radial-gradient(circle at top left, rgba(143, 211, 255, 0.36), transparent 28%),
    radial-gradient(circle at top right, rgba(255, 214, 140, 0.24), transparent 24%),
    linear-gradient(180deg, #f7f8ff 0%, #eef3ff 50%, #f8fbff 100%);
}

.scroll-content {
  min-height: 100vh;
  padding: 24rpx 24rpx 56rpx;
  box-sizing: border-box;
  background: transparent;
}

.hero-shell {
  margin-bottom: 24rpx;
}

.hero-panel {
  position: relative;
  padding: calc(var(--status-bar-height) + 20rpx) 28rpx 28rpx;
  border-radius: 36rpx;
  overflow: hidden;
  background:
    radial-gradient(circle at top right, rgba(255, 255, 255, 0.35), transparent 28%),
    linear-gradient(135deg, #ff7f73 0%, #ff9f80 38%, #4b6bfb 100%);
  color: #ffffff;
  box-shadow: 0 24rpx 50rpx rgba(75, 107, 251, 0.22);
}

.hero-top {
  display: flex;
  justify-content: space-between;
  gap: 24rpx;
  margin-bottom: 28rpx;
}

.hero-greeting {
  display: block;
  font-size: 42rpx;
  font-weight: 700;
}

.hero-caption {
  display: block;
  margin-top: 12rpx;
  font-size: 24rpx;
  line-height: 1.6;
  color: rgba(255, 255, 255, 0.86);
}

.hero-weather {
  min-width: 132rpx;
  padding: 18rpx 20rpx;
  border-radius: 24rpx;
  background: rgba(255, 255, 255, 0.16);
  text-align: center;
  backdrop-filter: blur(14px);
}

.weather-label,
.weather-campus {
  display: block;
}

.weather-label {
  font-size: 28rpx;
  font-weight: 600;
}

.weather-campus {
  margin-top: 8rpx;
  font-size: 22rpx;
  opacity: 0.84;
}

.search-box {
  display: flex;
  align-items: center;
  height: 84rpx;
  padding: 0 24rpx;
  border-radius: 999rpx;
  background: rgba(255, 255, 255, 0.18);
  backdrop-filter: blur(14px);
}

.search-placeholder {
  margin-left: 14rpx;
  font-size: 26rpx;
  color: rgba(255, 255, 255, 0.92);
}

.hero-stats {
  display: grid;
  grid-template-columns: repeat(3, 1fr);
  gap: 16rpx;
  margin-top: 28rpx;
}

.stat-card {
  padding: 18rpx 16rpx;
  border-radius: 24rpx;
  background: rgba(255, 255, 255, 0.14);
  transition: transform 0.18s ease, background 0.18s ease;
}

.stat-card:active {
  transform: scale(0.98);
  background: rgba(255, 255, 255, 0.2);
}

.stat-value {
  display: block;
  font-size: 34rpx;
  font-weight: 700;
}

.stat-label {
  display: block;
  margin-top: 8rpx;
  font-size: 22rpx;
  color: rgba(255, 255, 255, 0.78);
}

.section-card {
  @include section-shell;
  margin-bottom: 24rpx;
  padding: 28rpx;
}

.section-heading {
  display: flex;
  align-items: center;
  justify-content: space-between;
  margin-bottom: 24rpx;
}

.section-title {
  display: block;
  font-size: 32rpx;
  font-weight: 700;
  color: $uni-text-color;
}

.section-subtitle {
  display: block;
  margin-top: 8rpx;
  font-size: 22rpx;
  color: $uni-text-color-tertiary;
}

.section-action {
  padding: 10rpx 18rpx;
  border-radius: 999rpx;
  background: $uni-bg-color-grey;
  color: $campus-secondary;
  font-size: 22rpx;
}

.feature-grid {
  display: grid;
  grid-template-columns: repeat(4, 1fr);
  gap: 20rpx 12rpx;
}

.feature-item {
  text-align: center;
}

.feature-icon {
  width: 96rpx;
  height: 96rpx;
  margin: 0 auto 14rpx;
  border-radius: 28rpx;
  display: flex;
  align-items: center;
  justify-content: center;
  overflow: hidden;
  box-shadow: 0 16rpx 30rpx rgba(75, 107, 251, 0.16);
}

.feature-icon-image {
  width: 100%;
  height: 100%;
  display: block;
}

.feature-name {
  display: block;
  font-size: 24rpx;
  font-weight: 600;
  color: $uni-text-color;
  @include text-ellipsis(1);
}

.feature-empty {
  padding-top: 12rpx;
  text-align: center;
}

.feature-empty-text {
  font-size: 22rpx;
  color: $uni-text-color-tertiary;
}

.spotlight-scroll {
  white-space: nowrap;
}

.spotlight-row {
  display: inline-flex;
  gap: 18rpx;
  padding-right: 24rpx;
  box-sizing: border-box;
}

.spotlight-card {
  width: 420rpx;
  min-height: 240rpx;
  padding: 24rpx;
  border-radius: 30rpx;
  color: #ffffff;
  box-shadow: 0 24rpx 40rpx rgba(75, 107, 251, 0.18);
}

.spotlight-tag {
  display: inline-block;
  padding: 8rpx 16rpx;
  border-radius: 999rpx;
  background: rgba(255, 255, 255, 0.18);
  font-size: 20rpx;
}

.spotlight-title {
  display: block;
  margin-top: 22rpx;
  font-size: 34rpx;
  font-weight: 700;
}

.spotlight-desc {
  display: block;
  margin-top: 12rpx;
  font-size: 24rpx;
  line-height: 1.6;
  color: rgba(255, 255, 255, 0.86);
}

.spotlight-meta {
  display: block;
  margin-top: 22rpx;
  font-size: 22rpx;
}

.agenda-list {
  display: flex;
  flex-direction: column;
  gap: 18rpx;
}

.agenda-item {
  display: flex;
  align-items: center;
  padding: 18rpx 20rpx;
  border-radius: 24rpx;
  background: $uni-bg-color-grey;
}

.agenda-dot {
  width: 16rpx;
  height: 16rpx;
  border-radius: 50%;
  margin-right: 18rpx;
}

.agenda-content {
  flex: 1;
}

.agenda-title {
  display: block;
  font-size: 26rpx;
  font-weight: 600;
  color: $uni-text-color;
}

.agenda-desc {
  display: block;
  margin-top: 8rpx;
  font-size: 22rpx;
  color: $uni-text-color-secondary;
}

.agenda-heat {
  padding: 10rpx 16rpx;
  border-radius: 999rpx;
  background: #ffffff;
  font-size: 20rpx;
  color: $campus-secondary;
}

.hot-list {
  display: flex;
  flex-direction: column;
  gap: 18rpx;
}

.hot-item {
  display: flex;
  align-items: flex-start;
  gap: 12rpx;
}

.hot-rank-badge {
  width: 46rpx;
  min-width: 46rpx;
  padding-top: 16rpx;
  display: flex;
  justify-content: center;
}

.hot-rank {
  width: 38rpx;
  height: 38rpx;
  border-radius: 50%;
  display: flex;
  align-items: center;
  justify-content: center;
  background: rgba(140, 150, 176, 0.12);
  color: #8c96b0;
  font-size: 21rpx;
  font-weight: 700;
  box-shadow: inset 0 0 0 1rpx rgba(140, 150, 176, 0.1);
}

.rank-first {
  background: linear-gradient(135deg, #ff8f84 0%, #ffb29e 100%);
  color: #ffffff;
  box-shadow: 0 8rpx 16rpx rgba(255, 143, 132, 0.18);
}

.rank-second {
  background: linear-gradient(135deg, #6d86ff 0%, #99b2ff 100%);
  color: #ffffff;
  box-shadow: 0 8rpx 16rpx rgba(109, 134, 255, 0.18);
}

.rank-third {
  background: linear-gradient(135deg, #56cfa0 0%, #8ce0c1 100%);
  color: #ffffff;
  box-shadow: 0 8rpx 16rpx rgba(86, 207, 160, 0.18);
}

.hot-card-wrap {
  flex: 1;
  min-width: 0;
}

.safe-area {
  height: 48rpx;
}

.iconfont {
  font-family: "iconfont" !important;
  font-style: normal;
  -webkit-font-smoothing: antialiased;
  -moz-osx-font-smoothing: grayscale;
}

.icon-search:before {
  content: "\e67d";
}

.icon-grid-fill:before {
  content: "\e7c8";
}
</style>
