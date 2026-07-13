<template>
  <view class="settings-page">
    <view class="section-card">
      <text class="section-title">意见反馈</text>
      <text class="section-desc">你可以提交界面问题、功能建议或者校园内容治理意见。</text>
      <textarea v-model="content" class="feedback-box" placeholder="写下你希望我们改进的地方"></textarea>
      <view class="submit-btn" @click="submitFeedback">提交反馈</view>
    </view>
  </view>
</template>

<script setup lang="ts">
import {ref} from "vue";

const content = ref("");
const submitFeedback = () => {
  uni.showToast({ title: content.value.trim() ? "反馈已提交" : "请先填写内容", icon: content.value.trim() ? "success" : "none" });
};
</script>

<style lang="scss" scoped>
.settings-page { min-height:100vh; padding:24rpx; }
.section-card { @include section-shell; padding:24rpx; }
.section-title { display:block; font-size:30rpx; font-weight:700; color:$uni-text-color; }
.section-desc { display:block; margin-top:10rpx; font-size:22rpx; line-height:1.6; color:$uni-text-color-secondary; }
.feedback-box { width:100%; min-height:260rpx; margin-top:20rpx; padding:20rpx; border-radius:24rpx; background:$uni-bg-color-grey; font-size:24rpx; color:$uni-text-color; }
.submit-btn { height:86rpx; margin-top:20rpx; border-radius:24rpx; display:flex; align-items:center; justify-content:center; background:linear-gradient(135deg,#ff6f61 0%,#ff9c7f 100%); color:#fff; font-size:26rpx; font-weight:700; }
</style>
