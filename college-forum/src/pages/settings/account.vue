<template>
  <view class="settings-page">
    <view class="settings-group">
      <view class="settings-card">
        <view class="settings-row" @click="goProfileEdit">
          <text class="settings-label">编辑个人信息</text>
          <text class="settings-arrow">></text>
        </view>
      </view>
    </view>

    <view class="settings-section-title">客服帮助</view>

    <view class="settings-group">
      <view class="settings-card">
        <view class="settings-row" @click="contactUs">
          <text class="settings-label">联系我们</text>
          <text class="settings-arrow">></text>
        </view>
      </view>
    </view>

    <view class="settings-group">
      <view class="settings-card">
        <view class="settings-row" @click="showAboutUs">
          <text class="settings-label">关于我们</text>
          <view class="settings-row-right">
            <text class="settings-meta">版本 1.11.52</text>
            <text class="settings-arrow">></text>
          </view>
        </view>
      </view>
    </view>
  </view>
</template>

<script setup lang="ts">
import {onShow} from "@dcloudio/uni-app";
import {ensureAuthorized} from "@/utils/auth";

const goProfileEdit = () => {
  uni.navigateTo({ url: "/pages/settings/profile" });
};

const contactUs = () => {
  uni.showModal({
    title: "联系我们",
    content: "如果你有问题反馈、功能建议或合作想法，可以先通过项目维护者的联系方式进行沟通。",
    showCancel: false,
    confirmText: "好的",
  });
};

const showAboutUs = () => {
  uni.showModal({
    title: "关于我们",
    content: "这是一个面向校园交流、分享与互动的论坛项目，持续围绕帖子、社交和消息体验进行完善。",
    showCancel: false,
    confirmText: "我知道了",
  });
};

onShow(() => {
  if (!ensureAuthorized()) return;
});
</script>

<style lang="scss" scoped>
.settings-page {
  min-height: 100vh;
  padding: 24rpx;
  background: $uni-bg-color-page;
}

.settings-group {
  display: flex;
  flex-direction: column;
  gap: 18rpx;
}

.settings-group + .settings-section-title,
.settings-section-title + .settings-group,
.settings-group + .settings-group {
  margin-top: 22rpx;
}

.settings-section-title,
.settings-label,
.settings-meta,
.settings-arrow {
  display: block;
}

.settings-section-title {
  padding-left: 8rpx;
  font-size: 24rpx;
  color: #a5adbf;
}

.settings-card {
  @include section-shell;
  border-radius: 30rpx;
  overflow: hidden;
}

.settings-row,
.settings-row-right {
  display: flex;
  align-items: center;
}

.settings-row {
  justify-content: space-between;
  gap: 16rpx;
  min-height: 120rpx;
  padding: 0 28rpx;
}

.settings-row-right {
  gap: 18rpx;
  flex-shrink: 0;
}

.settings-label {
  font-size: 28rpx;
  color: $uni-text-color;
}

.settings-meta {
  font-size: 22rpx;
  color: #a5adbf;
}

.settings-arrow {
  font-size: 30rpx;
  color: #c0c6d6;
}
</style>
