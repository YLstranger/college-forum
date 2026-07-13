<template>
  <view class="relation-page">
    <view class="section-card">
      <view class="section-heading">
        <view>
          <text class="section-title">我的关注</text>
          <text class="section-subtitle">你正在关注的同学和内容创作者</text>
        </view>
      </view>

      <view v-if="users.length" class="relation-list">
        <view v-for="item in users" :key="item.id" class="relation-item">
          <view class="relation-entry" @click="goUserHome(item)">
            <image
              v-if="item.avatarUrl || item.avatar"
              :src="item.avatarUrl || item.avatar"
              mode="aspectFill"
              class="relation-avatar"
            ></image>
            <view v-else class="relation-avatar avatar-fallback">{{ getInitial(item.nickName || item.username) }}</view>
            <view class="relation-main">
              <text class="relation-name">{{ item.nickName || item.username }}</text>
              <text class="relation-desc">{{ item.bio || "这个同学还没有填写简介。" }}</text>
            </view>
          </view>

          <view
            class="relation-action active"
            :class="{ spin: flashFollowedId === item.id, loading: actionLoading }"
            @click="toggleFollow(item)"
          >
            <view v-if="actionLoading && flashFollowedId === item.id" class="relation-spinner"></view>
            {{ item.followed ? "已关注" : "关注" }}
          </view>
        </view>
      </view>

      <view v-else class="empty-panel">
        <text class="empty-title">你还没有关注任何人</text>
        <text class="empty-desc">遇到有价值的内容创作者，可以从这里统一管理。</text>
      </view>
    </view>
  </view>
</template>

<script setup lang="ts">
import {ref} from "vue";
import {onShow} from "@dcloudio/uni-app";
import {currentUserApi, followingListApi, followUserApi, unfollowUserApi, type UserRelationItem,} from "@/api/user";
import {ensureAuthorized} from "@/utils/auth";
import {navigateToUserHome} from "@/utils/user-home";

const users = ref<UserRelationItem[]>([]);
const actionLoading = ref(false);
const flashFollowedId = ref("");

const getInitial = (value: string) => value.slice(0, 1).toUpperCase();

const loadData = async () => {
  const userRes = await currentUserApi();
  const userId = userRes.data.result.id;
  const relationRes = await followingListApi(userId, { pageNum: 1, pageSize: 50 });
  users.value = relationRes.data.result.items || [];
};

const toggleFollow = async (item: UserRelationItem) => {
  if (actionLoading.value) return;
  if (item.followed) {
    uni.showModal({
      title: "取消关注",
      content: "取消关注后将不再接收对方动态，是否继续？",
      confirmColor: "#6372f2",
      success: async (res) => {
        if (!res.confirm) return;
        actionLoading.value = true;
        try {
          await unfollowUserApi(item.id);
          item.followed = false;
          users.value = users.value.filter((user) => user.id !== item.id);
        } finally {
          actionLoading.value = false;
        }
      },
    });
    return;
  }

  actionLoading.value = true;
  flashFollowedId.value = item.id;
  try {
    await followUserApi(item.id);
    item.followed = true;
    setTimeout(() => {
      if (flashFollowedId.value === item.id) {
        flashFollowedId.value = "";
      }
    }, 700);
  } finally {
    actionLoading.value = false;
  }
};

const goUserHome = (item: UserRelationItem) => {
  navigateToUserHome({ userId: item.id });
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
}

.section-card {
  @include section-shell;
  padding: 24rpx;
}

.section-heading {
  display: flex;
  justify-content: space-between;
  gap: 16rpx;
}

.section-title,
.section-subtitle,
.relation-name,
.relation-desc,
.empty-title,
.empty-desc {
  display: block;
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

.relation-list {
  margin-top: 18rpx;
  display: flex;
  flex-direction: column;
  gap: 14rpx;
}

.relation-item {
  display: flex;
  align-items: center;
  gap: 14rpx;
  padding: 18rpx;
  border-radius: 22rpx;
  background: $uni-bg-color-grey;
}

.relation-entry {
  flex: 1;
  min-width: 0;
  display: flex;
  align-items: center;
  gap: 14rpx;
}

.relation-avatar,
.avatar-fallback {
  width: 76rpx;
  height: 76rpx;
  border-radius: 50%;
  flex-shrink: 0;
}

.avatar-fallback {
  display: flex;
  align-items: center;
  justify-content: center;
  background: rgba(75, 107, 251, 0.12);
  color: $campus-secondary;
  font-size: 28rpx;
  font-weight: 700;
}

.relation-main {
  flex: 1;
  min-width: 0;
}

.relation-name {
  font-size: 26rpx;
  font-weight: 600;
  color: $uni-text-color;
}

.relation-desc {
  margin-top: 8rpx;
  font-size: 20rpx;
  color: $uni-text-color-tertiary;
  @include text-ellipsis(2);
}

.relation-action {
  min-width: 90rpx;
  padding: 8rpx 14rpx;
  border-radius: 999rpx;
  background: #fff;
  color: $campus-secondary;
  font-size: 20rpx;
  display: flex;
  align-items: center;
  justify-content: center;
}

.relation-action.active {
  background: rgba(75, 107, 251, 0.1);
}

.relation-action.loading {
  opacity: 0.72;
}

.relation-action.spin {
  background: rgba(75, 107, 251, 0.08);
}

.relation-spinner {
  width: 20rpx;
  height: 20rpx;
  margin-right: 6rpx;
  border-radius: 50%;
  border: 3rpx solid rgba(99, 114, 242, 0.18);
  border-top-color: rgba(99, 114, 242, 0.96);
  animation: relation-spin 0.7s linear infinite;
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

@keyframes relation-spin {
  0% {
    transform: rotate(0deg);
  }
  100% {
    transform: rotate(360deg);
  }
}
</style>
