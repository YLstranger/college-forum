<template>
  <view class="home-page">
    <view class="scroll-content">
      <view class="home-tools">
        <view class="search-box" @click="goToSearch">
          <uni-icons type="search" size="17" color="#697678" />
          <text>搜索帖子</text>
        </view>
        <button class="compose" @click="openPublish">
          <uni-icons type="compose" size="18" color="#ffffff" /> 写帖
        </button>
      </view>
      <view class="section-card hot-section">
        <view class="section-heading">
          <text class="section-title">校园热帖</text>
          <text class="section-action" @click="goToHotList">查看热榜 ›</text>
        </view>

        <view class="hot-list">
          <view v-for="(item, index) in hotList" :key="item.id" class="hot-item">
            <view class="hot-rank-badge">
              <view class="hot-rank" :class="{ 'rank-first': index === 0 }">{{ index + 1 }}</view>
            </view>
            <view class="hot-card-wrap">
              <PostCard
                :item="item"
                chip-tone="slate"
                :time-text="formatPostTime(item.createTime)"
                @click="goToPostDetail(item)"
              />
            </view>
          </view>
        </view>

        <view v-if="!hotList.length" class="feature-empty">
          <text class="feature-empty-text">暂无热门帖子</text>
        </view>
      </view>

      <view class="activity-links">
        <view v-for="item in heroStats" :key="item.key" class="activity-link" @click="handleStatClick(item.key)">
          <text class="activity-value">{{ item.value }}</text>
          <text>{{ item.label }}</text>
        </view>
      </view>
      <view class="section-card feature-section">
        <view class="section-heading">
          <view>
            <text class="section-title">论坛板块</text>
          </view>
        </view>

        <view class="feature-grid">
          <view v-for="item in quickForums" :key="item.id" class="feature-item" @click="handleGridClick(item)">
            <view class="feature-icon" :style="{ background: item.color }">
              <image
                v-if="item.iconUrl || item.icon"
                :src="item.iconUrl || item.icon"
                mode="aspectFill"
                class="feature-icon-image"
              />
              <uni-icons v-else type="list" size="20" color="#ffffff" />
            </view>
            <text class="feature-name">{{ item.name }}</text>
          </view>
        </view>

        <view v-if="!quickForums.length" class="feature-empty">
          <text class="feature-empty-text">当前还没有可展示的板块</text>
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
  color: string;
};

type HomeStatKey = "today" | "active" | "second-hand";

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

const forumColors = ["#315575", "#496755", "#955345", "#655879"];

const quickForums = computed<QuickForumItem[]>(() =>
  forums.value.slice(0, 8).map((item, index) => ({
    id: item.id,
    forumId: item.id,
    name: item.forumName,
    icon: item.icon,
    iconUrl: item.iconUrl,
    color: forumColors[index % forumColors.length],
  })),
);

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

const openPublish = () => uni.navigateTo({ url: "/pages/publish/index" });

const goToSearch = () => {
  uni.navigateTo({ url: "/pages/search/index" });
};

const goToHotList = () => {
  uni.navigateTo({ url: "/pages/hot/index" });
};

const goToPostDetail = (item: { id: string }) => {
  uni.navigateTo({ url: `/pages/post/detail?id=${item.id}` });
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
.home-page { min-height: 100vh; background: white; }
.scroll-content { padding: 20rpx 36rpx 32rpx; }
.home-tools, .search-box, .compose, .activity-links, .activity-link, .section-heading {
  display: flex;
  align-items: center;
}
.home-tools { gap: 18rpx; }
.search-box {
  flex: 1;
  gap: 12rpx;
  height: 76rpx;
  padding: 0 22rpx;
  border-radius: 14rpx;
  background: #f2f4f3;
  color: #606e70;
  font-size: 26rpx;
}
.compose {
  justify-content: center;
  margin: 0;
  padding: 0 22rpx;
  gap: 8rpx;
  height: 76rpx;
  border-radius: 14rpx;
  background: #294b48;
  color: white;
  font-size: 27rpx;
}
.section-heading { justify-content: space-between; margin: 24rpx 0 4rpx; min-height: 80rpx; }
.section-title { font-size: 38rpx; font-weight: 650; color: #243431; }
.section-action { padding: 18rpx 0 18rpx 18rpx; font-size: 25rpx; color: #526865; }
.hot-item { display: flex; gap: 16rpx; border-bottom: 1rpx solid #e7ebea; }
.hot-rank-badge { width: 26rpx; flex-shrink: 0; padding-top: 27rpx; }
.hot-rank { font-size: 24rpx; line-height: 34rpx; color: #6a7776; font-variant-numeric: tabular-nums; }
.rank-first { color: #ab4b37; font-weight: 700; }
.hot-card-wrap { flex: 1; min-width: 0; }
.activity-links { justify-content: space-between; border-bottom: 1rpx solid #e7ebea; padding: 8rpx 0; }
.activity-link { gap: 8rpx; min-height: 84rpx; color: #596969; font-size: 23rpx; }
.activity-value { color: #263d39; font-size: 28rpx; font-weight: 600; }
.feature-grid { display: flex; flex-wrap: wrap; }
.feature-item { width: 25%; text-align: center; padding: 16rpx 0; }
.feature-icon { width: 72rpx; height: 72rpx; margin: auto; overflow: hidden; display: flex; align-items: center; justify-content: center; border-radius: 20rpx; }
.feature-icon-image { width: 100%; height: 100%; }
.feature-name { display: block; font-size: 24rpx; margin-top: 8rpx; }
.feature-empty { padding: 28rpx 0; color: $uni-text-color-secondary; font-size: 26rpx; }
.safe-area { height: 48rpx; }
</style>
