<template>
  <view class="settings-page">
    <view class="hero-card">
      <text class="hero-title">校园实名认证</text>
      <text class="hero-subtitle">认证后可以发布、私信和进入更多校园功能。</text>
    </view>
    <view class="section-card">
      <view class="status-row">
        <text class="status-label">当前状态</text>
        <text class="status-value">已认证</text>
      </view>
      <view class="field-list">
        <view class="field-item"><text>学校</text><text>清华大学</text></view>
        <view class="field-item"><text>年级</text><text>2022 级</text></view>
        <view class="field-item"><text>院系</text><text>软件工程</text></view>
      </view>
    </view>
  </view>
</template>

<style lang="scss" scoped>
.settings-page { min-height:100vh; padding:24rpx; }
.hero-card,.section-card { @include section-shell; padding:24rpx; margin-bottom:20rpx; }
.hero-card { background: linear-gradient(135deg, #3ccf91 0%, #86e4c1 100%); color:#fff; }
.hero-title { display:block; font-size:36rpx; font-weight:700; }
.hero-subtitle { display:block; margin-top:10rpx; font-size:24rpx; color:rgba(255,255,255,0.84); }
.status-row,.field-item { display:flex; align-items:center; justify-content:space-between; }
.status-label { font-size:28rpx; font-weight:700; color:$uni-text-color; }
.status-value { padding:10rpx 16rpx; border-radius:999rpx; background:rgba(60,207,145,0.12); color:$campus-accent; font-size:22rpx; }
.field-list { margin-top:18rpx; display:flex; flex-direction:column; gap:14rpx; }
.field-item { padding:18rpx; border-radius:22rpx; background:$uni-bg-color-grey; font-size:24rpx; color:$uni-text-color-secondary; }
</style>
