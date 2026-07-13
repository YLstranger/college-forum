<template>
  <view class="history-page">
    <view class="hero-card">
      <view class="hero-main">
        <text class="hero-title">浏览历史</text>
        <text class="hero-subtitle">你最近看过的帖子会自动保存在这里。</text>
      </view>
      <view class="hero-badge">{{ total }}</view>
    </view>

    <view class="section-card">
      <view class="section-head">
        <view>
          <text class="section-title">最近浏览</text>
          <text class="section-subtitle">按最近打开的时间倒序排列</text>
        </view>
        <text v-if="historyList.length" class="section-action" @click="handleClear">清空历史</text>
      </view>

      <view v-if="historyList.length" class="card-list">
        <PostCard
          v-for="item in historyList"
          :key="item.id"
          :item="item"
          :time-text="formatDate(item.viewedAt)"
          chip-tone="blue"
          @click="goDetail(item.postId)"
        />
      </view>

      <view v-else class="empty-panel">
        <text class="empty-title">还没有浏览记录</text>
        <text class="empty-desc">去广场或首页看看内容，这里会自动记录。</text>
      </view>
    </view>
  </view>
</template>

<script setup lang="ts">
import {ref} from "vue";
import {onShow} from "@dcloudio/uni-app";
import PostCard from "@/components/PostCard.vue";
import {clearPostHistoryApi, type PostHistoryItem, postHistoryPageApi} from "@/api/post";
import {ensureAuthorized} from "@/utils/auth";

const historyList = ref<PostHistoryItem[]>([]);
const total = ref(0);

const loadData = async () => {
  const res = await postHistoryPageApi({ pageNum: 1, pageSize: 50 });
  historyList.value = res.data.result.items || [];
  total.value = res.data.result.total || 0;
};

const formatDate = (value: string) => value?.replace("T", " ").slice(0, 16) || "";

const goDetail = (id: string) => {
  uni.navigateTo({ url: `/pages/post/detail?id=${id}` });
};

const handleClear = () => {
  uni.showModal({
    title: "清空浏览历史",
    content: "清空后将无法恢复，是否继续？",
    confirmColor: "#ff6f61",
    success: async (res) => {
      if (!res.confirm) return;
      await clearPostHistoryApi();
      historyList.value = [];
      total.value = 0;
      uni.showToast({ title: "已清空", icon: "success" });
    },
  });
};

onShow(() => {
  if (!ensureAuthorized()) return;
  void loadData();
});
</script>

<style lang="scss" scoped>
.history-page {
  min-height: 100vh;
  padding: 24rpx;
  background: #f7f8ff;
}

.hero-card,
.section-card {
  @include section-shell;
}

.hero-card {
  display: flex;
  align-items: flex-start;
  justify-content: space-between;
  gap: 20rpx;
  padding: 28rpx;
  background:
    radial-gradient(circle at right top, rgba(173, 214, 255, 0.3) 0%, rgba(173, 214, 255, 0) 34%),
    linear-gradient(135deg, #5f8eff 0%, #7eabff 56%, #b5dcff 100%);
}

.hero-main {
  min-width: 0;
}

.hero-title,
.hero-subtitle,
.hero-badge,
.section-title,
.section-subtitle,
.empty-title,
.empty-desc,
.section-action {
  display: block;
}

.hero-title {
  font-size: 38rpx;
  font-weight: 700;
  color: #ffffff;
}

.hero-subtitle {
  margin-top: 10rpx;
  font-size: 22rpx;
  line-height: 1.7;
  color: rgba(255, 255, 255, 0.88);
}

.hero-badge {
  min-width: 88rpx;
  padding: 12rpx 18rpx;
  border-radius: 999rpx;
  background: rgba(255, 255, 255, 0.2);
  box-shadow: inset 0 0 0 1rpx rgba(255, 255, 255, 0.14);
  text-align: center;
  font-size: 26rpx;
  font-weight: 700;
  color: #ffffff;
}

.section-card {
  margin-top: 24rpx;
  padding: 28rpx;
}

.section-head {
  display: flex;
  align-items: flex-start;
  justify-content: space-between;
  gap: 16rpx;
}

.section-title {
  font-size: 30rpx;
  font-weight: 700;
  color: $uni-text-color;
}

.section-subtitle {
  margin-top: 8rpx;
  font-size: 22rpx;
  color: $uni-text-color-tertiary;
}

.section-action {
  padding: 10rpx 18rpx;
  border-radius: 999rpx;
  background: rgba(95, 142, 255, 0.08);
  font-size: 22rpx;
  color: #5f8eff;
}

.card-list {
  margin-top: 22rpx;
  display: flex;
  flex-direction: column;
  gap: 18rpx;
}

.empty-panel {
  padding: 36rpx 24rpx 20rpx;
  text-align: center;
}

.empty-title {
  font-size: 34rpx;
  font-weight: 700;
  color: $uni-text-color;
}

.empty-desc {
  margin-top: 12rpx;
  font-size: 24rpx;
  line-height: 1.7;
  color: $uni-text-color-secondary;
}
</style>
