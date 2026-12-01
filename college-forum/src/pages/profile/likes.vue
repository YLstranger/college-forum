<template>
  <view class="relation-page">
    <view class="hero-card hero-card-amber">
      <view>
        <text class="hero-title">我的点赞</text>
        <text class="hero-subtitle">这里展示你点过赞的帖子，方便回看内容。</text>
      </view>
      <view class="hero-badge">{{ total }}</view>
    </view>

    <view class="section-card">
      <view class="section-heading">
        <view>
          <text class="section-title">点赞列表</text>
          <text class="section-subtitle">按最近点赞顺序展示</text>
        </view>
      </view>

      <view v-if="likes.length" class="card-list">
        <PostCard
          v-for="item in likes"
          :key="item.id"
          :item="item"
          :time-text="formatDate(item.createTime)"
          chip-tone="amber"
          @click="goDetail(item.id)"
        />
      </view>

      <view v-else class="empty-panel">
        <text class="empty-title">还没有点赞内容</text>
        <text class="empty-desc">看到喜欢的帖子点个赞，这里会自动同步。</text>
      </view>
    </view>
  </view>
</template>

<script setup lang="ts">
import {ref} from "vue";
import {onShow} from "@dcloudio/uni-app";
import PostCard from "@/components/PostCard.vue";
import {myLikedPostListApi, type PostItem} from "@/api/post";
import {ensureAuthorized} from "@/utils/auth";

const likes = ref<PostItem[]>([]);
const total = ref(0);

const formatDate = (value: string) => value?.replace("T", " ").slice(0, 16) || "";

const loadData = async () => {
  const res = await myLikedPostListApi({ pageNum: 1, pageSize: 50, sort: "latest" });
  likes.value = res.data.result.items || [];
  total.value = res.data.result.total || 0;
};

const goDetail = (id: string) => {
  uni.navigateTo({ url: `/pages/post/detail?id=${id}` });
};

onShow(() => {
  if (!ensureAuthorized()) return;
  void loadData();
});
</script>

<style lang="scss" scoped>
.relation-page {
  min-height: 100vh;
  padding: 24rpx;
  background: $uni-bg-color-page;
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
  padding: 24rpx;
}

.hero-card-amber {
  background:
    radial-gradient(circle at right top, rgba(255, 215, 158, 0.34) 0%, rgba(255, 215, 158, 0) 34%),
    linear-gradient(135deg, #f3a24c 0%, #f8c26b 54%, #fde0ab 100%);
}

.hero-title,
.hero-subtitle,
.hero-badge,
.section-title,
.section-subtitle,
.empty-title,
.empty-desc {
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
  background: rgba(255, 255, 255, 0.18);
  text-align: center;
  font-size: 26rpx;
  font-weight: 700;
  color: #ffffff;
}

.section-card {
  margin-top: 24rpx;
  padding: 24rpx;
}

.section-heading {
  display: flex;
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
