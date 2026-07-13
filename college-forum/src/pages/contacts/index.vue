<template>
  <view class="list-page">
    <view class="hero-card">
      <text class="hero-title">通讯录</text>
      <text class="hero-subtitle">把你已经关注的同学整理在这里，发起私聊更直接。</text>
    </view>

    <view class="section-card">
      <view class="section-header">
        <text class="section-title">我的联系人</text>
        <text class="section-action">{{ contacts.length }} 人</text>
      </view>
      <view v-if="contacts.length" class="person-list">
        <view v-for="item in contacts" :key="item.id" class="person-item" @click="goToChat(item)">
          <image :src="item.avatarUrl || item.avatar || defaultAvatar(item.nickName)" mode="aspectFill" class="person-avatar"></image>
          <view class="person-main">
            <text class="person-name">{{ item.nickName }}</text>
            <text class="person-desc">{{ item.bio || "这个同学还没有留下简介" }}</text>
          </view>
          <text class="person-tag">{{ item.major || "校园好友" }}</text>
        </view>
      </view>
      <view v-else class="empty-state">
        <u-icon name="account" size="64" color="#c8cede"></u-icon>
        <text class="empty-title">还没有联系人</text>
        <text class="empty-subtitle">先去主页或广场关注感兴趣的同学。</text>
      </view>
    </view>
  </view>
</template>

<script setup lang="ts">
import {ref} from "vue";
import {onShow} from "@dcloudio/uni-app";
import type {UserRelationItem} from "@/api/user";
import {currentUserApi, followingListApi} from "@/api/user";
import {ensureAuthorized} from "@/utils/auth";

const contacts = ref<UserRelationItem[]>([]);

const defaultAvatar = (name?: string) => {
  const text = encodeURIComponent((name || "聊").slice(0, 1));
  return `https://via.placeholder.com/88x88/4b6bfb/ffffff?text=${text}`;
};

const loadContacts = async () => {
  const currentUserRes = await currentUserApi();
  const userId = currentUserRes.data.result.id;
  const res = await followingListApi(userId, { pageNum: 1, pageSize: 100 });
  contacts.value = res.data.result.items;
};

const goToChat = (item: UserRelationItem) => {
  uni.navigateTo({
    url: `/pages/chat/detail?targetUserId=${item.id}&name=${encodeURIComponent(item.nickName)}&major=${encodeURIComponent(item.major || "")}`,
  });
};

onShow(async () => {
  if (!ensureAuthorized()) return;
  await loadContacts();
});
</script>

<style lang="scss" scoped>
.list-page {
  min-height: 100vh;
  padding: 24rpx;
}

.hero-card,
.section-card {
  @include section-shell;
  padding: 24rpx;
  margin-bottom: 20rpx;
}

.hero-card {
  background: linear-gradient(135deg, #4b6bfb 0%, #8fd3ff 100%);
  color: #fff;
}

.hero-title {
  display: block;
  font-size: 36rpx;
  font-weight: 700;
}

.hero-subtitle {
  display: block;
  margin-top: 10rpx;
  font-size: 24rpx;
  color: rgba(255, 255, 255, 0.84);
}

.section-header,
.person-item {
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

.person-list {
  margin-top: 18rpx;
  display: flex;
  flex-direction: column;
  gap: 14rpx;
}

.person-item {
  gap: 14rpx;
  padding: 18rpx;
  border-radius: 22rpx;
  background: $uni-bg-color-grey;
}

.person-avatar {
  width: 76rpx;
  height: 76rpx;
  border-radius: 50%;
}

.person-main {
  flex: 1;
  min-width: 0;
}

.person-name,
.person-desc {
  display: block;
}

.person-name {
  font-size: 26rpx;
  font-weight: 600;
  color: $uni-text-color;
}

.person-desc {
  margin-top: 8rpx;
  font-size: 20rpx;
  color: $uni-text-color-tertiary;
}

.person-tag {
  padding: 8rpx 14rpx;
  border-radius: 999rpx;
  background: #fff;
  font-size: 20rpx;
  color: $campus-secondary;
}

.empty-state {
  display: flex;
  flex-direction: column;
  align-items: center;
  padding: 80rpx 0 36rpx;
}

.empty-title {
  margin-top: 18rpx;
  font-size: 28rpx;
  color: $uni-text-color-secondary;
}

.empty-subtitle {
  margin-top: 8rpx;
  font-size: 22rpx;
  color: $uni-text-color-tertiary;
}
</style>
