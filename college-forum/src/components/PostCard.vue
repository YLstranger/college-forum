<template>
  <view class="post-card" @click="handleClick">
    <view class="post-top">
      <text v-if="item.authorName" class="post-author">{{ item.authorName }}</text>
      <text v-if="item.authorName" class="author-separator">·</text>
      <text class="forum-chip" :class="`forum-chip--${chipTone}`">{{ item.forumName || "校园论坛" }}</text>
    </view>

    <view class="post-body">
      <view class="post-copy">
        <text class="post-title">{{ item.title || "未命名帖子" }}</text>
        <text v-if="item.content" class="post-summary">{{ item.content }}</text>
      </view>
      <image v-if="item.coverUrl" class="post-cover" :src="item.coverUrl" mode="aspectFill" lazy-load />
    </view>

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
  authorName?: string;
  coverUrl?: string;
  viewCount?: number;
  likeCount?: number;
  commentCount?: number;
}

withDefaults(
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


const handleClick = () => {
  emit("click");
};
</script>

<style lang="scss" scoped>
.post-card {
  padding: 24rpx 0;
  background: white;
}
.post-top, .post-body, .post-bottom, .post-meta { display: flex; }
.post-top { align-items: baseline; gap: 8rpx; }
.post-author, .forum-chip {
  max-width: 48%;
  font-size: 24rpx;
  line-height: 34rpx;
  color: #596a69;
  @include text-ellipsis(1);
}
.author-separator { color: #899693; }
.forum-chip--coral { color: #855143; }
.forum-chip--amber { color: #775b30; }
.forum-chip--blue { color: #475f72; }
.forum-chip--violet { color: #685476; }
.post-body { align-items: flex-start; gap: 16rpx; margin-top: 9rpx; }
.post-copy { flex: 1; min-width: 0; }
.post-cover { width: 136rpx; height: 136rpx; border-radius: 10rpx; flex-shrink: 0; }
.post-title,
.post-summary,
.post-time,
.meta-item,
.meta-dot {
  display: block;
}

.post-title {
  font-size: 34rpx;
  line-height: 1.42;
  font-weight: 700;
  color: $uni-text-color;
  @include text-ellipsis(2);
}

.post-summary {
  margin-top: 8rpx;
  font-size: 28rpx;
  line-height: 1.6;
  color: $uni-text-color-secondary;
  @include text-ellipsis(2);
}

.post-bottom {
  align-items: baseline;
  flex-wrap: wrap;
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
  font-size: 24rpx;
  color: $uni-text-color-tertiary;
}
</style>
