<template>
  <view class="post-card" @click="handleClick">
    <view class="post-top">
      <view class="post-top-spacer"></view>
      <text class="forum-chip" :class="`forum-chip--${chipTone}`">{{ item.forumName || "校园论坛" }}</text>
    </view>

    <text class="post-title">{{ item.title || "未命名帖子" }}</text>
    <text class="post-summary">{{ item.content || "暂无内容" }}</text>

    <view class="post-bottom">
      <view class="post-meta">
        <text class="meta-item">{{ item.viewCount || 0 }} 浏览</text>
        <text class="meta-dot">·</text>
        <text class="meta-item">{{ item.likeCount || 0 }} 点赞</text>
        <text class="meta-dot">·</text>
        <text class="meta-item">{{ item.commentCount || 0 }} 评论</text>
      </view>
      <text v-if="timeText" class="post-time">{{ timeText }}</text>
    </view>
  </view>
</template>

<script setup lang="ts">
export interface PostCardData {
  id?: string;
  postId?: string;
  title?: string;
  content?: string;
  forumName?: string;
  viewCount?: number;
  likeCount?: number;
  commentCount?: number;
}

const props = withDefaults(
  defineProps<{
    item: PostCardData;
    timeText?: string;
    chipTone?: "coral" | "amber" | "blue" | "violet" | "slate";
  }>(),
  {
    chipTone: "coral",
  },
);

const emit = defineEmits<{
  click: [];
}>();

const chipTone = props.chipTone;

const handleClick = () => {
  emit("click");
};
</script>

<style lang="scss" scoped>
.post-card {
  padding: 20rpx 20rpx 18rpx;
  border-radius: 24rpx;
  background: linear-gradient(180deg, #ffffff 0%, $campus-mist 100%);
  box-shadow:
    0 10rpx 20rpx rgba(82, 98, 146, 0.045),
    inset 0 0 0 1rpx rgba(236, 241, 255, 0.9);
}

.post-top,
.post-bottom,
.post-meta {
  display: flex;
}

.post-top {
  align-items: flex-start;
  justify-content: space-between;
  gap: 16rpx;
}

.post-top-spacer {
  flex: 1;
}

.forum-chip {
  padding: 6rpx 12rpx;
  border-radius: 999rpx;
  background: rgba(255, 111, 97, 0.06);
  border: 1rpx solid rgba(255, 111, 97, 0.08);
  color: #ff8578;
  font-size: 20rpx;
}

.forum-chip--coral {
  background: rgba(255, 111, 97, 0.06);
  border-color: rgba(255, 111, 97, 0.08);
  color: #ff8578;
}

.forum-chip--blue {
  background: rgba(95, 142, 255, 0.08);
  border-color: rgba(95, 142, 255, 0.1);
  color: #5f8eff;
}

.forum-chip--amber {
  background: rgba(255, 180, 84, 0.1);
  border-color: rgba(255, 180, 84, 0.12);
  color: #f39a2f;
}

.forum-chip--violet {
  background: rgba(107, 118, 255, 0.08);
  border-color: rgba(107, 118, 255, 0.1);
  color: #6b76ff;
}

.forum-chip--slate {
  background: rgba(140, 150, 176, 0.08);
  border-color: rgba(140, 150, 176, 0.1);
  color: #8c96b0;
}

.post-title,
.post-summary,
.post-time,
.meta-item,
.meta-dot {
  display: block;
}

.post-title {
  margin-top: 8rpx;
  font-size: 26rpx;
  font-weight: 700;
  color: $uni-text-color;
  @include text-ellipsis(1);
}

.post-summary {
  margin-top: 8rpx;
  font-size: 22rpx;
  line-height: 1.6;
  color: $uni-text-color-secondary;
  @include text-ellipsis(2);
}

.post-bottom {
  align-items: flex-end;
  justify-content: space-between;
  gap: 16rpx;
  margin-top: 14rpx;
}

.post-meta {
  align-items: center;
  gap: 8rpx;
  flex-wrap: wrap;
}

.meta-item,
.meta-dot,
.post-time {
  font-size: 20rpx;
  color: $uni-text-color-tertiary;
}
</style>
