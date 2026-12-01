<template>
  <view class="relation-page">
    <view class="hero-card hero-card-violet">
      <view>
        <text class="hero-title">收到的赞</text>
        <text class="hero-subtitle">这里展示你发布后收到过赞的帖子。</text>
      </view>
      <view class="hero-badge">{{ totalLikes }}</view>
    </view>

    <view class="section-card">
      <view class="section-heading">
        <view>
          <text class="section-title">获赞帖子</text>
          <text class="section-subtitle">按最近收到点赞的时间排序</text>
        </view>
      </view>

      <view v-if="posts.length" class="card-list">
        <PostCard
          v-for="item in posts"
          :key="item.id"
          :item="item"
          :time-text="formatDate(item.createTime)"
          chip-tone="violet"
          @click="goDetail(item.id)"
        />
      </view>

      <view v-else class="empty-panel">
        <text class="empty-title">还没有收到赞</text>
        <text class="empty-desc">先发布一些内容，收到点赞后这里会自动更新。</text>
      </view>
    </view>
  </view>
</template>

<script setup lang="ts">
import {ref} from "vue";
import {onShow} from "@dcloudio/uni-app";
import PostCard from "@/components/PostCard.vue";
import {currentUserApi} from "@/api/user";
import {myReceivedLikedPostListApi, type PostItem} from "@/api/post";
import {ensureAuthorized} from "@/utils/auth";

const posts = ref<PostItem[]>([]);
const totalLikes = ref(0);

const formatDate = (value: string) => value?.replace("T", " ").slice(0, 16) || "";

const loadData = async () => {
  const [userRes, postRes] = await Promise.all([
    currentUserApi(),
    myReceivedLikedPostListApi({ pageNum: 1, pageSize: 50, sort: "latest" }),
  ]);
  totalLikes.value = userRes.data.result.likes || 0;
  posts.value = postRes.data.result.items || [];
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

.hero-card-violet {
  background: linear-gradient(135deg, #6b76ff 0%, #8da4ff 100%);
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
