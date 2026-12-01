<template>
  <view class="search-page">
    <view class="search-hero">
      <view class="search-input">
        <uni-icons type="search" size="18" color="#8b93ab"></uni-icons>
        <input
          v-model="keyword"
          class="search-field"
          confirm-type="search"
          placeholder="搜帖子、活动、课程和二手"
          @confirm="handleSearch"
        />
      </view>
      <text class="search-cancel" @click="clearKeyword">清空</text>
    </view>

    <view class="section-card">
      <view class="section-header">
        <text class="section-title">大家正在搜</text>
        <text class="section-action">实时更新</text>
      </view>
      <view class="tag-wall">
        <text
          v-for="item in trendingKeywords"
          :key="item"
          class="tag-chip"
          @click="fillKeyword(item)"
        >
          {{ item }}
        </text>
      </view>
    </view>

    <view class="section-card">
      <view class="section-header">
        <text class="section-title">最近搜索</text>
        <text class="section-action" @click="recentSearches = []">清空记录</text>
      </view>
      <view class="recent-list">
        <view
          v-for="item in recentSearches"
          :key="item"
          class="recent-item"
          @click="fillKeyword(item)"
        >
          <uni-icons type="loop" size="16" color="#8b93ab"></uni-icons>
          <text class="recent-text">{{ item }}</text>
        </view>
      </view>
    </view>

    <view class="section-card">
      <view class="section-header">
        <text class="section-title">匹配结果</text>
        <text class="section-action">{{ filteredResults.length }} 条</text>
      </view>
      <view class="result-list">
        <view
          v-for="item in filteredResults"
          :key="item.id"
          class="result-card"
          @click="goToPostDetail(item.id)"
        >
          <view class="result-top">
            <text class="result-topic">{{ item.topic }}</text>
            <text class="result-time">{{ item.time }}</text>
          </view>
          <text class="result-title">{{ item.title }}</text>
          <text class="result-summary">{{ item.summary }}</text>
          <view class="result-meta">
            <text>{{ item.author }}</text>
            <text>·</text>
            <text>{{ item.heat }}</text>
          </view>
        </view>
      </view>
    </view>
  </view>
</template>

<script setup lang="ts">
import {computed, ref} from "vue";

const keyword = ref("");
const trendingKeywords = ref(["选课攻略", "考研自习", "春招面经", "二手平板", "社团招新", "夜宵地图"]);
const recentSearches = ref(["高数复习", "宿舍改造", "图书馆抢座"]);
const results = ref([
  { id: "1", topic: "学习", title: "2026 春季选课攻略", summary: "整理各学院热门课程和老师风格。", author: "林北", time: "2 小时前", heat: "256 赞" },
  { id: "2", topic: "生活", title: "图书馆自习位预约心得", summary: "高峰时段避坑和最安静区域实测。", author: "阿禾", time: "今天", heat: "189 收藏" },
  { id: "3", topic: "二手", title: "出一台 95 新平板", summary: "支持面交验机，价格比校内群更友好。", author: "Zero", time: "昨天", heat: "21 想要" },
]);

const filteredResults = computed(() => {
  const text = keyword.value.trim().toLowerCase();
  if (!text) return results.value;
  return results.value.filter((item) =>
    [item.title, item.summary, item.topic, item.author].some((field) =>
      field.toLowerCase().includes(text)
    )
  );
});

const fillKeyword = (value: string) => {
  keyword.value = value;
};

const clearKeyword = () => {
  keyword.value = "";
};

const handleSearch = () => {
  const text = keyword.value.trim();
  if (!text) return;
  recentSearches.value = [text, ...recentSearches.value.filter((item) => item !== text)].slice(0, 5);
};

const goToPostDetail = (id: string) => {
  uni.navigateTo({ url: `/pages/post/detail?id=${id}` });
};
</script>

<style lang="scss" scoped>
.search-page {
  min-height: 100vh;
  padding: 24rpx;
}

.search-hero,
.section-header,
.recent-item,
.result-top,
.result-meta {
  display: flex;
  align-items: center;
  justify-content: space-between;
}

.search-hero {
  gap: 16rpx;
  margin-bottom: 20rpx;
}

.search-input,
.section-card,
.result-card {
  @include section-shell;
}

.search-input {
  flex: 1;
  display: flex;
  align-items: center;
  gap: 12rpx;
  padding: 0 22rpx;
  height: 88rpx;
}

.search-field {
  flex: 1;
  font-size: 26rpx;
  color: $uni-text-color;
}

.search-cancel {
  font-size: 24rpx;
  color: $campus-secondary;
}

.section-card {
  padding: 24rpx;
  margin-bottom: 20rpx;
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

.tag-wall {
  display: flex;
  flex-wrap: wrap;
  gap: 14rpx;
  margin-top: 20rpx;
}

.tag-chip {
  padding: 12rpx 18rpx;
  border-radius: 999rpx;
  background: $uni-bg-color-grey;
  color: $campus-secondary;
  font-size: 22rpx;
}

.recent-list,
.result-list {
  display: flex;
  flex-direction: column;
  gap: 14rpx;
  margin-top: 20rpx;
}

.recent-item {
  justify-content: flex-start;
  gap: 12rpx;
  padding: 16rpx 18rpx;
  border-radius: 22rpx;
  background: $uni-bg-color-grey;
}

.recent-text {
  font-size: 24rpx;
  color: $uni-text-color-secondary;
}

.result-card {
  padding: 22rpx;
}

.result-topic {
  padding: 8rpx 14rpx;
  border-radius: 999rpx;
  background: rgba(75, 107, 251, 0.1);
  color: $campus-secondary;
  font-size: 20rpx;
}

.result-time,
.result-meta {
  font-size: 20rpx;
  color: $uni-text-color-tertiary;
}

.result-title {
  display: block;
  margin-top: 14rpx;
  font-size: 28rpx;
  font-weight: 700;
  color: $uni-text-color;
}

.result-summary {
  display: block;
  margin-top: 10rpx;
  font-size: 22rpx;
  line-height: 1.6;
  color: $uni-text-color-secondary;
}

.result-meta {
  justify-content: flex-start;
  gap: 8rpx;
  margin-top: 14rpx;
}
</style>
