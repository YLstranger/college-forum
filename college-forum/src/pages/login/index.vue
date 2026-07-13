<template>
  <view class="login-page">
    <view class="login-hero">
      <text class="login-title">校园论坛</text>
      <text class="login-subtitle">登录后即可进入论坛、广场、消息等功能页面。</text>
    </view>

    <view class="login-card">
      <view class="login-field">
        <text class="field-label">账号</text>
        <input v-model="form.username" class="field-input" placeholder="请输入已存在的用户名" />
      </view>
      <view class="login-field">
        <text class="field-label">密码</text>
        <input v-model="form.password" password class="field-input" placeholder="请输入密码" />
      </view>

      <view class="tenant-tip">当前租户：{{ tenantId }}</view>

      <view class="login-btn" @click="handleLogin">
        <text>{{ loading ? "登录中..." : "登录" }}</text>
      </view>
    </view>
  </view>
</template>

<script setup lang="ts">
import {reactive, ref} from "vue";
import {onShow} from "@dcloudio/uni-app";
import {loginApi, persistToken} from "@/api/auth";
import {connectChatSocket} from "@/utils/chatSocket";
import {encryptLoginPassword} from "@/utils/encrypt";
import {hasLogin, HOME_TAB} from "@/utils/auth";
import {getTenantId} from "@/utils/http";

const tenantId = getTenantId();
const loading = ref(false);

const form = reactive({
  username: "",
  password: "",
});

const handleLogin = async () => {
  if (!form.username.trim() || !form.password.trim()) {
    uni.showToast({ title: "请输入账号和密码", icon: "none" });
    return;
  }

  try {
    loading.value = true;
    const encryptedPassword = encryptLoginPassword(form.password);
    if (!encryptedPassword) {
      uni.showToast({ title: "密码加密失败，请重试", icon: "none" });
      return;
    }
    const res = await loginApi({
      username: form.username.trim(),
      password: encryptedPassword,
    });

    persistToken(res.data.result);
    void connectChatSocket();
    uni.showToast({ title: "登录成功", icon: "success" });
    setTimeout(() => {
      uni.switchTab({ url: HOME_TAB });
    }, 400);
  } finally {
    loading.value = false;
  }
};

onShow(() => {
  if (hasLogin()) {
    uni.switchTab({ url: HOME_TAB });
  }
});
</script>

<style lang="scss" scoped>
.login-page {
  min-height: 100vh;
  padding: calc(var(--status-bar-height) + 56rpx) 24rpx 24rpx;
  background:
    radial-gradient(circle at top left, rgba(143, 211, 255, 0.4), transparent 30%),
    linear-gradient(180deg, #f5f7ff 0%, #eef3ff 100%);
}

.login-hero {
  padding: 24rpx 8rpx 36rpx;
}

.login-title {
  display: block;
  font-size: 56rpx;
  font-weight: 700;
  color: #27304d;
}

.login-subtitle {
  display: block;
  margin-top: 12rpx;
  font-size: 26rpx;
  line-height: 1.6;
  color: #697289;
}

.login-card {
  padding: 28rpx;
  border-radius: 32rpx;
  background: rgba(255, 255, 255, 0.92);
  box-shadow: 0 24rpx 48rpx rgba(75, 107, 251, 0.12);
}

.login-field {
  margin-bottom: 20rpx;
}

.field-label {
  display: block;
  margin-bottom: 10rpx;
  font-size: 24rpx;
  font-weight: 600;
  color: #27304d;
}

.field-input {
  width: 100%;
  height: 86rpx;
  padding: 0 20rpx;
  border-radius: 24rpx;
  background: #f4f6fb;
  font-size: 24rpx;
  color: #27304d;
}

.tenant-tip {
  margin-top: 6rpx;
  font-size: 22rpx;
  color: #8b93ab;
}

.login-btn {
  height: 88rpx;
  margin-top: 24rpx;
  border-radius: 24rpx;
  display: flex;
  align-items: center;
  justify-content: center;
  background: linear-gradient(135deg, #ff6f61 0%, #4b6bfb 100%);
  color: #fff;
  font-size: 28rpx;
  font-weight: 700;
}
</style>
