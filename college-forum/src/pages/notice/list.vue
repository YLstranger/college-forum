<template>
  <view class="list-page">
    <view class="section-card">
      <view class="section-header">
        <text class="section-title">{{ pageTitle }}</text>
        <text class="section-action" @click="readAll">全部已读</text>
      </view>
      <text class="section-count">共 {{ notices.length }} 条</text>

      <view v-if="notices.length" class="notice-list">
        <view v-for="item in notices" :key="item.id" class="notice-item" @click="handleNotice(item)">
          <view class="notice-dot" :class="{ read: item.isRead }"></view>
          <view class="notice-main">
            <text class="notice-title">{{ item.title }}</text>
            <text class="notice-desc">{{ item.content }}</text>
            <text class="notice-link">{{ resolveNoticeLinkText(item) }}</text>
          </view>
          <text class="notice-time">{{ formatDate(item.createTime) }}</text>
        </view>
      </view>
      <view v-else class="empty-panel">
        <text class="empty-title">暂无通知</text>
        <text class="empty-desc">新的互动和系统提醒会出现在这里</text>
      </view>
    </view>
  </view>
</template>

<script setup lang="ts">
import {onLoad, onPullDownRefresh} from "@dcloudio/uni-app";
import {ref} from "vue";
import {commentDetailApi} from "@/api/comment";
import {type NoticeItem, noticeListApi, readAllNoticeApi, readNoticeApi} from "@/api/notice";

const pageTitle = ref("通知");
const type = ref("");
const notices = ref<NoticeItem[]>([]);

const formatDate = (value: string) => value?.replace("T", " ").slice(0, 16) || "";

const loadData = async () => {
  const res = await noticeListApi({type: type.value, pageNum: 1, pageSize: 50});
  notices.value = res.data.result.items || [];
};

const resolveNoticeLinkText = (item: NoticeItem) => {
  if (item.bizType === 1 && item.bizId) {
    return "查看相关帖子";
  }
  if (item.bizType === 2 && item.bizId) {
    return "查看对应评论";
  }
  if (item.bizType === 3) {
    return "查看关注列表";
  }
  return "查看通知详情";
};

const markRead = async (item: NoticeItem) => {
  if (item.isRead) return;
  await readNoticeApi(item.id);
  item.isRead = true;
};

const readAll = async () => {
  const hasUnread = notices.value.some((item) => !item.isRead);
  if (!hasUnread) {
    uni.showToast({title: "当前没有未读通知", icon: "none"});
    return;
  }
  await readAllNoticeApi({type: type.value || undefined});
  notices.value = notices.value.map((item) => ({...item, isRead: true}));
  uni.showToast({title: "本页通知已全部标记已读", icon: "success"});
};

const navigateByNotice = async (item: NoticeItem) => {
  if (item.bizType === 1 && item.bizId) {
    uni.navigateTo({url: `/pages/post/detail?id=${item.bizId}`});
    return;
  }
  if (item.bizType === 2 && item.bizId) {
    const res = await commentDetailApi(item.bizId);
    const comment = res.data.result;
    uni.navigateTo({url: `/pages/post/detail?id=${comment.postId}&comment=1&commentId=${comment.id}`});
    return;
  }
  if (item.bizType === 3) {
    uni.navigateTo({url: "/pages/profile/fans"});
    return;
  }
  uni.showToast({title: "该通知暂无跳转页面", icon: "none"});
};

const handleNotice = async (item: NoticeItem) => {
  await markRead(item);
  await navigateByNotice(item);
};

const handleRefresh = async () => {
  try {
    await loadData();
    uni.showToast({title: "通知已刷新", icon: "success"});
  } finally {
    uni.stopPullDownRefresh();
  }
};

onPullDownRefresh(handleRefresh);

onLoad(async (options) => {
  type.value = String(options?.type || "");
  if (type.value === "mention") pageTitle.value = "@我的";
  if (type.value === "like") pageTitle.value = "收到的赞";
  if (type.value === "system") pageTitle.value = "系统通知";
  await loadData();
});
</script>

<style lang="scss" scoped>
.list-page {
  min-height: 100vh;
  padding: 24rpx;
}

.section-card {
  @include section-shell;
  padding: 24rpx;
}

.section-header, .notice-item {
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
  color: $campus-secondary;
}

.section-count {
  display: block;
  margin-top: 10rpx;
  font-size: 22rpx;
  color: $uni-text-color-tertiary;
}

.notice-list {
  margin-top: 18rpx;
  display: flex;
  flex-direction: column;
  gap: 14rpx;
}

.notice-item {
  align-items: flex-start;
  gap: 14rpx;
  padding: 18rpx;
  border-radius: 22rpx;
  background: $uni-bg-color-grey;
}

.notice-dot {
  width: 14rpx;
  height: 14rpx;
  border-radius: 50%;
  margin-top: 12rpx;
  background: $campus-primary;
}

.notice-dot.read {
  background: $uni-border-color;
}

.notice-main {
  flex: 1;
}

.notice-title, .notice-desc, .notice-link {
  display: block;
}

.notice-title {
  font-size: 26rpx;
  font-weight: 600;
  color: $uni-text-color;
}

.notice-desc {
  margin-top: 8rpx;
  font-size: 22rpx;
  line-height: 1.6;
  color: $uni-text-color-secondary;
}

.notice-link {
  margin-top: 10rpx;
  font-size: 20rpx;
  color: $campus-secondary;
}

.notice-time {
  font-size: 20rpx;
  color: $uni-text-color-tertiary;
}

.empty-panel {
  padding: 48rpx 0 24rpx;
  text-align: center;
}

.empty-title {
  font-size: 28rpx;
  font-weight: 700;
  color: $uni-text-color;
}

.empty-desc {
  margin-top: 10rpx;
  font-size: 22rpx;
  color: $uni-text-color-tertiary;
}
</style>
