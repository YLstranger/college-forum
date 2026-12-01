<template>
  <view class="profile-edit-page">
    <view v-if="loaded && form" class="profile-edit-card">
      <view class="avatar-row">
        <image
          v-if="form.avatarUrl || form.avatar"
          :src="form.avatarUrl || form.avatar"
          mode="aspectFill"
          class="avatar"
        />
        <view v-else class="avatar avatar-fallback">{{ userInitial }}</view>

        <view class="avatar-meta">
          <text class="meta-title">{{ form.nickName || form.username }}</text>
          <text class="meta-subtitle">@{{ form.username }}</text>
        </view>
      </view>

      <view class="form-list">
        <view class="form-item">
          <text class="form-label">昵称</text>
          <input
            v-model="nickNameDraft"
            class="form-input"
            maxlength="20"
            placeholder="请输入昵称"
          />
        </view>

        <view class="form-item" @click="chooseSex">
          <text class="form-label">性别</text>
          <view class="form-value-row">
            <text class="form-value">{{ sexLabel }}</text>
            <text class="form-arrow">></text>
          </view>
        </view>
      </view>

      <view class="save-btn" :class="{ disabled: saving }" @click="submit">
        {{ saving ? "保存中..." : "保存修改" }}
      </view>
    </view>

    <view v-else class="profile-edit-card loading-card">
      <text class="loading-text">个人信息加载中...</text>
    </view>
  </view>
</template>

<script setup lang="ts">
import {computed, ref} from "vue";
import {onShow} from "@dcloudio/uni-app";
import {type CurrentUser, currentUserApi, updateUserProfileApi} from "@/api/user";
import {ensureAuthorized} from "@/utils/auth";

const SEX_OPTIONS = ["男", "女", "TA"];

const form = ref<CurrentUser | null>(null);
const loaded = ref(false);
const saving = ref(false);
const nickNameDraft = ref("");
const sexDraft = ref("TA");

const userInitial = computed(() => {
  const name = form.value?.nickName || form.value?.username || "U";
  return name.slice(0, 1).toUpperCase();
});

const sexLabel = computed(() => sexDraft.value || "TA");

const loadData = async () => {
  loaded.value = false;
  try {
    const res = await currentUserApi();
    form.value = res.data.result;
    nickNameDraft.value = res.data.result.nickName || res.data.result.username || "";
    sexDraft.value = res.data.result.sex || "TA";
  } catch {
    form.value = null;
  } finally {
    loaded.value = true;
  }
};

const chooseSex = () => {
  if (saving.value) return;
  uni.showActionSheet({
    itemList: SEX_OPTIONS,
    success: ({ tapIndex }) => {
      sexDraft.value = SEX_OPTIONS[tapIndex] || "TA";
    },
  });
};

const submit = async () => {
  if (!form.value || saving.value) return;
  const nickName = nickNameDraft.value.trim();
  if (!nickName) {
    uni.showToast({ title: "请输入昵称", icon: "none" });
    return;
  }
  try {
    saving.value = true;
    await updateUserProfileApi({
      nickName,
      sex: sexDraft.value,
    });
    uni.showToast({ title: "已保存", icon: "success" });
  } finally {
    saving.value = false;
  }
};

onShow(() => {
  if (!ensureAuthorized()) return;
  void loadData();
});
</script>

<style lang="scss" scoped>
.profile-edit-page {
  min-height: 100vh;
  padding: 24rpx;
  background: $uni-bg-color-page;
}

.profile-edit-card {
  @include section-shell;
  padding: 28rpx;
  border-radius: 32rpx;
}

.loading-card {
  min-height: 240rpx;
  display: flex;
  align-items: center;
  justify-content: center;
}

.loading-text {
  font-size: 26rpx;
  color: $uni-text-color-tertiary;
}

.avatar-row,
.avatar-meta,
.form-item,
.form-value-row {
  display: flex;
  align-items: center;
}

.avatar-row {
  gap: 18rpx;
}

.avatar,
.avatar-fallback {
  width: 96rpx;
  height: 96rpx;
  border-radius: 28rpx;
  flex-shrink: 0;
}

.avatar-fallback {
  display: flex;
  align-items: center;
  justify-content: center;
  background: linear-gradient(135deg, rgba(255, 111, 97, 0.18) 0%, rgba(75, 107, 251, 0.16) 100%);
  font-size: 34rpx;
  font-weight: 700;
  color: $campus-primary;
}

.avatar-meta {
  flex-direction: column;
  align-items: flex-start;
  min-width: 0;
}

.meta-title {
  font-size: 32rpx;
  font-weight: 700;
  color: $uni-text-color;
}

.meta-subtitle {
  margin-top: 6rpx;
  font-size: 22rpx;
  color: $uni-text-color-tertiary;
}

.form-list {
  margin-top: 24rpx;
}

.form-item {
  justify-content: space-between;
  gap: 20rpx;
  min-height: 112rpx;
  border-top: 1rpx solid rgba(228, 233, 246, 0.9);
}

.form-label {
  font-size: 26rpx;
  color: $uni-text-color;
}

.form-input,
.form-value,
.form-arrow,
.save-btn {
  display: block;
}

.form-input {
  flex: 1;
  min-width: 0;
  text-align: right;
  font-size: 26rpx;
  color: $uni-text-color;
}

.form-value-row {
  gap: 12rpx;
}

.form-value {
  font-size: 26rpx;
  color: $uni-text-color-secondary;
}

.form-arrow {
  font-size: 28rpx;
  color: #c0c6d6;
}

.save-btn {
  margin-top: 24rpx;
  height: 92rpx;
  border-radius: 999rpx;
  background: linear-gradient(135deg, $campus-primary 0%, #ff8a7f 100%);
  line-height: 92rpx;
  text-align: center;
  font-size: 28rpx;
  font-weight: 700;
  color: #ffffff;
}

.save-btn.disabled {
  opacity: 0.7;
}
</style>
