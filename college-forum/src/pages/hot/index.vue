<template>
  <view class="hot-page">
    <view class="hero-card">
      <text class="hero-title">校园热榜</text>
      <text class="hero-subtitle">今天大家讨论最多的话题和帖子</text>
      <view class="hero-metrics">
        <view v-for="item in metrics" :key="item.label" class="metric-card">
          <text class="metric-value">{{ item.value }}</text>
          <text class="metric-label">{{ item.label }}</text>
        </view>
      </view>
    </view>

    <view class="section-card">
      <view class="section-header">
        <text class="section-title">话题趋势</text>
        <text class="section-action">近 24 小时</text>
      </view>
      <view class="trend-list">
        <view v-for="item in trends" :key="item.name" class="trend-item">
          <view class="trend-left">
            <text class="trend-name">#{{ item.name }}</text>
            <text class="trend-meta">{{ item.meta }}</text>
          </view>
          <text class="trend-heat">{{ item.heat }}</text>
        </view>
      </view>
    </view>

    <view class="section-card">
      <view class="section-header">
        <text class="section-title">热门帖子</text>
        <text class="section-action">榜单每小时更新</text>
      </view>
      <view class="rank-list">
        <view
          v-for="(item, index) in ranking"
          :key="item.id"
          class="rank-card"
          @click="goToPostDetail(item.id)"
        >
          <view class="rank-index" :class="`top-${index + 1}`">{{ index + 1 }}</view>
          <view class="rank-main">
            <text class="rank-title">{{ item.title }}</text>
            <text class="rank-summary">{{ item.summary }}</text>
            <view class="rank-meta">
              <text>{{ item.author }}</text>
              <text>·</text>
              <text>{{ item.likes }} 赞</text>
              <text>·</text>
              <text>{{ item.comments }} 评论</text>
            </view>
          </view>
        </view>
      </view>
    </view>
  </view>
</template>

<script setup lang="ts">
import {ref} from "vue";

const metrics = ref([
  { label: "今日热帖", value: "36" },
  { label: "新增话题", value: "14" },
  { label: "活跃用户", value: "1.9k" },
]);

const trends = ref([
  { name: "考试周互助", meta: "复习资料和答疑讨论最集中", heat: "热度 98" },
  { name: "社团招新", meta: "音乐社、桌游社和戏剧社最活跃", heat: "热度 93" },
  { name: "周末短途", meta: "骑行、露营和摄影搭子都在组队", heat: "热度 88" },
]);

const ranking = ref([
  { id: "1", title: "2026 春季选课避坑指南", summary: "高评分老师和课程体验一次看完。", author: "林北", likes: 256, comments: 43 },
  { id: "2", title: "图书馆抢座时间点总结", summary: "哪些区域最安静，几点去最稳。", author: "阿禾", likes: 189, comments: 31 },
  { id: "3", title: "50 元以内夜宵地图", summary: "下课后最值得冲的校门口小店合集。", author: "汤圆", likes: 342, comments: 58 },
  { id: "4", title: "计算机专业四年路线图", summary: "课程、项目和实习怎么排更顺。", author: "周洲", likes: 421, comments: 67 },
]);

const goToPostDetail = (id: string) => {
  uni.navigateTo({ url: `/pages/post/detail?id=${id}` });
};
</script>

<style lang="scss" scoped>
.hot-page {
  min-height: 100vh;
  padding: 24rpx;
}

.hero-card,
.section-card,
.rank-card {
  @include section-shell;
}

.hero-card,
.section-card {
  padding: 24rpx;
  margin-bottom: 20rpx;
}

.hero-card {
  background: linear-gradient(135deg, #ff6f61 0%, #ff9c7f 42%, #ffca57 100%);
  color: #ffffff;
}

.hero-title {
  display: block;
  font-size: 38rpx;
  font-weight: 700;
}

.hero-subtitle {
  display: block;
  margin-top: 10rpx;
  font-size: 24rpx;
  color: rgba(255, 255, 255, 0.86);
}

.hero-metrics {
  display: grid;
  grid-template-columns: repeat(3, 1fr);
  gap: 14rpx;
  margin-top: 22rpx;
}

.metric-card {
  padding: 18rpx 14rpx;
  border-radius: 22rpx;
  background: rgba(255, 255, 255, 0.16);
}

.metric-value,
.metric-label,
.section-title,
.rank-title,
.rank-summary,
.trend-name,
.trend-meta {
  display: block;
}

.metric-value {
  font-size: 30rpx;
  font-weight: 700;
}

.metric-label {
  margin-top: 8rpx;
  font-size: 20rpx;
  color: rgba(255, 255, 255, 0.8);
}

.section-header,
.trend-item,
.rank-card {
  display: flex;
  align-items: center;
  justify-content: space-between;
}

.section-title {
  font-size: 30rpx;
  font-weight: 700;
  color: $uni-text-color;
}

.section-action {
  font-size: 22rpx;
  color: $uni-text-color-tertiary;
}

.trend-list,
.rank-list {
  display: flex;
  flex-direction: column;
  gap: 14rpx;
  margin-top: 20rpx;
}

.trend-item {
  padding: 18rpx 20rpx;
  border-radius: 22rpx;
  background: $uni-bg-color-grey;
}

.trend-name {
  font-size: 24rpx;
  font-weight: 600;
  color: $uni-text-color;
}

.trend-meta {
  margin-top: 8rpx;
  font-size: 20rpx;
  color: $uni-text-color-tertiary;
}

.trend-heat {
  font-size: 22rpx;
  color: $campus-primary;
}

.rank-card {
  gap: 18rpx;
  padding: 20rpx;
}

.rank-index {
  width: 56rpx;
  height: 56rpx;
  border-radius: 18rpx;
  display: flex;
  align-items: center;
  justify-content: center;
  background: $uni-bg-color-grey;
  color: $uni-text-color-secondary;
  font-weight: 700;
}

.rank-index.top-1 { background: linear-gradient(135deg, #ff6f61 0%, #ff9c7f 100%); color: #fff; }
.rank-index.top-2 { background: linear-gradient(135deg, #4b6bfb 0%, #8fd3ff 100%); color: #fff; }
.rank-index.top-3 { background: linear-gradient(135deg, #3ccf91 0%, #86e4c1 100%); color: #fff; }

.rank-main {
  flex: 1;
  min-width: 0;
}

.rank-title {
  font-size: 28rpx;
  font-weight: 700;
  color: $uni-text-color;
}

.rank-summary {
  margin-top: 10rpx;
  font-size: 22rpx;
  line-height: 1.6;
  color: $uni-text-color-secondary;
}

.rank-meta {
  display: flex;
  gap: 8rpx;
  margin-top: 12rpx;
  font-size: 20rpx;
  color: $uni-text-color-tertiary;
}
</style>
