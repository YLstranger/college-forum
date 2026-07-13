<template>
  <view class="manage-page">
    <view class="hero-card">
      <view>
        <text class="hero-title">{{ pageTitle }}</text>
        <text class="hero-subtitle">{{ pageSubtitle }}</text>
      </view>
      <view class="hero-badge">{{ posts.length }}</view>
    </view>

    <view class="section-card">
      <view class="section-head">
        <view>
          <text class="section-title">{{ pageTitle }}列表</text>
          <text class="section-subtitle">{{ pageHint }}</text>
        </view>
        <text v-if="pageType === 'published'" class="section-action" @click="goPublish">发布新帖</text>
      </view>

      <view v-if="posts.length" class="post-list">
        <view
          v-for="item in posts"
          :key="item.id"
          class="post-card"
          :class="{ disabled: pageType === 'draft' }"
          @click="handlePostClick(item)"
        >
          <view class="post-top">
            <text class="forum-chip">{{ item.forumName || "校园论坛" }}</text>
            <text class="post-time">{{ formatDate(item.createTime) }}</text>
          </view>
          <text class="post-title">{{ item.title }}</text>
          <text class="post-summary">{{ item.content }}</text>
          <view class="post-meta">
            <text class="meta-item">{{ item.viewCount }} 浏览</text>
            <text class="meta-dot">·</text>
            <text class="meta-item">{{ item.likeCount }} 点赞</text>
            <text class="meta-dot">·</text>
            <text class="meta-item">{{ item.commentCount }} 回复</text>
          </view>
          <view v-if="pageType === 'draft'" class="draft-tip">草稿暂不支持详情预览</view>
        </view>
      </view>

      <view v-else class="empty-panel">
        <text class="empty-title">{{ emptyTitle }}</text>
        <text class="empty-desc">{{ emptyDesc }}</text>
      </view>
    </view>
  </view>
</template>

<script setup lang="ts">
import {computed, ref} from "vue";
import {onLoad, onShow} from "@dcloudio/uni-app";
import {myPostListApi, type PostItem} from "@/api/post";
import {ensureAuthorized} from "@/utils/auth";

const pageType = ref<"published" | "draft">("published");
const posts = ref<PostItem[]>([]);

const pageTitle = computed(() => (pageType.value === "draft" ? "草稿" : "已发布"));
const pageSubtitle = computed(() =>
  pageType.value === "draft" ? "还没正式发出去的内容，都先收在这里。" : "已经发出去的帖子，会按时间整理在这里。",
);
const pageHint = computed(() =>
  pageType.value === "draft" ? "整理未发布内容，避免草稿堆在主页。" : "点击卡片可直接进入帖子详情。",
);
const emptyTitle = computed(() => (pageType.value === "draft" ? "还没有草稿" : "还没有已发布帖子"));
const emptyDesc = computed(() =>
  pageType.value === "draft" ? "你暂时没有保存中的内容。" : "先去广场发一篇帖子，个人页会更完整。",
);

const loadData = async () => {
  const status = pageType.value === "draft" ? 0 : 2;
  const res = await myPostListApi({ pageNum: 1, pageSize: 50, status, sort: "latest" });
  posts.value = res.data.result.items || [];
};

const formatDate = (value: string) => value?.replace("T", " ").slice(0, 16) || "";

const goPublish = () => {
  uni.navigateTo({ url: "/pages/publish/index" });
};

const handlePostClick = (item: PostItem) => {
  if (pageType.value === "draft") {
    uni.showToast({ title: "草稿暂不支持查看详情", icon: "none" });
    return;
  }
  uni.navigateTo({ url: `/pages/post/detail?id=${item.id}` });
};

onLoad((options) => {
  pageType.value = options?.type === "draft" ? "draft" : "published";
  uni.setNavigationBarTitle({ title: pageTitle.value });
});

onShow(() => {
  if (!ensureAuthorized()) return;
  void loadData();
});
</script>

<style lang="scss" scoped>
.manage-page {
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
  background: linear-gradient(135deg, #4b6bfb 0%, #88b7ff 100%);
}

.hero-title,
.hero-subtitle,
.hero-badge,
.section-title,
.section-subtitle,
.post-title,
.post-summary,
.empty-title,
.empty-desc,
.draft-tip {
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
  color: rgba(255, 255, 255, 0.86);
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
  padding: 28rpx;
}

.section-head,
.post-top,
.post-meta {
  display: flex;
}

.section-head,
.post-top {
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
  background: rgba(75, 107, 251, 0.1);
  font-size: 22rpx;
  color: $campus-secondary;
}

.post-list {
  display: flex;
  flex-direction: column;
  gap: 18rpx;
  margin-top: 22rpx;
}

.post-card {
  padding: 22rpx;
  border-radius: 26rpx;
  background: linear-gradient(180deg, #ffffff 0%, $campus-mist 100%);
}

.post-card.disabled {
  opacity: 0.92;
}

.forum-chip {
  padding: 8rpx 14rpx;
  border-radius: 999rpx;
  background: rgba(255, 111, 97, 0.1);
  color: $campus-primary;
  font-size: 20rpx;
}

.post-time,
.meta-item,
.meta-dot {
  font-size: 20rpx;
  color: $uni-text-color-tertiary;
}

.post-title {
  margin-top: 14rpx;
  font-size: 28rpx;
  font-weight: 700;
  color: $uni-text-color;
  @include text-ellipsis(1);
}

.post-summary {
  margin-top: 10rpx;
  font-size: 22rpx;
  line-height: 1.7;
  color: $uni-text-color-secondary;
  @include text-ellipsis(2);
}

.post-meta {
  align-items: center;
  gap: 8rpx;
  margin-top: 14rpx;
}

.draft-tip {
  margin-top: 14rpx;
  font-size: 20rpx;
  color: $campus-primary;
}

.empty-panel {
  padding: 72rpx 0 30rpx;
  text-align: center;
}

.empty-title {
  font-size: 30rpx;
  font-weight: 700;
  color: $uni-text-color;
}

.empty-desc {
  margin-top: 10rpx;
  font-size: 22rpx;
  color: $uni-text-color-tertiary;
}
</style>
