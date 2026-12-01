<template>
  <view class="publish-page">
    <view class="publish-scroll">
      <view class="section-card">
        <view class="info-grid">
          <view class="field-block field-surface">
            <text class="field-label">发布板块</text>
            <view class="picker-input" @click="openForumSheet">
              <view class="picker-main">
                <text class="picker-value">{{ currentForumName }}</text>
              </view>
              <text class="picker-arrow">></text>
            </view>
            <text v-if="submitted && !form.forumId" class="field-error">请选择发布板块</text>
          </view>

          <view class="field-block field-surface">
            <view class="field-heading">
              <text class="field-label">帖子标题</text>
              <text class="field-count">{{ titleCount }}/40</text>
            </view>
            <view class="title-input-wrap">
              <input
                v-model="form.title"
                class="text-input title-input"
                maxlength="40"
                placeholder="一句话概括你想表达的内容"
              />
            </view>
            <text v-if="submitted && !form.title.trim()" class="field-error">请输入帖子标题</text>
          </view>
        </view>
      </view>

      <view class="section-card">
        <view class="section-heading">
          <view>
            <text class="section-title">正文内容</text>
            <text class="section-subtitle">写清楚背景、诉求或者想交流的重点</text>
          </view>
        </view>

        <textarea
          v-model="form.content"
          class="text-area"
          maxlength="1000"
          auto-height
          placeholder="比如：事情背景、时间地点、你已经尝试过什么、希望大家怎么帮助你。"
        />
        <text v-if="submitted && !form.content.trim()" class="field-error">请输入帖子正文</text>

        <view class="content-footer">
          <text class="content-tip">提交后默认进入待审核状态</text>
          <text class="content-count">{{ contentCount }}/1000</text>
        </view>
      </view>

      <view class="safe-area"></view>
    </view>

    <view class="submit-bar">
      <view class="submit-info">
        <text class="submit-title">准备发布</text>
        <text class="submit-desc">{{ currentForumName }}</text>
      </view>
      <view class="publish-btn" @click="submitPost">
        <text>{{ loading ? "提交中..." : "提交审核" }}</text>
      </view>
    </view>

    <uni-popup ref="forumPopup" type="bottom" background-color="#ffffff" border-radius="24rpx 24rpx 0 0">
      <view class="forum-sheet">
      <view class="sheet-header">
        <view>
          <text class="sheet-title">选择发布板块</text>
        </view>
        <view class="sheet-close" @click="closeForumSheet">×</view>
      </view>

      <scroll-view class="sheet-list" scroll-y>
        <text v-if="!forums.length" class="sheet-option-desc">暂无可选板块</text>
        <view
          v-for="item in forums"
          :key="item.id"
          class="sheet-option"
          :class="{ active: item.id === form.forumId }"
          @click="selectForum(item)"
        >
          <view class="sheet-option-main">
            <text class="sheet-option-name">{{ item.forumName }}</text>
            <text v-if="item.description" class="sheet-option-desc">{{ item.description }}</text>
          </view>
          <view class="sheet-option-check">{{ item.id === form.forumId ? "✓" : "" }}</view>
        </view>
      </scroll-view>
      </view>
    </uni-popup>
  </view>
</template>

<script setup lang="ts">
import {computed, reactive, ref} from "vue";
import {onShow} from "@dcloudio/uni-app";
import {type ForumItem, forumListApi} from "@/api/forum";
import {publishPostApi} from "@/api/post";
import {ensureAuthorized} from "@/utils/auth";

const forums = ref<ForumItem[]>([]);
const loading = ref(false);
const submitted = ref(false);
const forumPopup = ref<{ open: () => void; close: () => void } | null>(null);

const form = reactive({
  forumId: "",
  title: "",
  content: "",
});

const titleCount = computed(() => form.title.trim().length);
const contentCount = computed(() => form.content.trim().length);
const currentForumName = computed(() => {
  return forums.value.find((item) => item.id === form.forumId)?.forumName || "请选择板块";
});

const loadForums = async () => {
  const res = await forumListApi();
  forums.value = res.data.result || [];
  if (!form.forumId && forums.value.length > 0) {
    form.forumId = forums.value[0].id;
  }
};

const openForumSheet = () => {
  uni.hideKeyboard();
  forumPopup.value?.open();
};

const closeForumSheet = () => {
  forumPopup.value?.close();
};

const selectForum = (item: ForumItem) => {
  form.forumId = item.id;
  forumPopup.value?.close();
};

const submitPost = async () => {
  if (loading.value) return;
  submitted.value = true;
  if (!form.forumId) {
    uni.showToast({ title: "请选择板块", icon: "none" });
    return;
  }
  if (!form.title.trim() || !form.content.trim()) {
    uni.showToast({ title: "请先补全标题和正文", icon: "none" });
    return;
  }

  try {
    loading.value = true;
    await publishPostApi({
      forumId: form.forumId,
      title: form.title.trim(),
      content: form.content.trim(),
      contentHtml: form.content.trim(),
    });
    uni.showToast({ title: "已提交审核", icon: "success" });
    setTimeout(() => {
      uni.navigateBack();
    }, 400);
  } finally {
    loading.value = false;
  }
};

onShow(() => {
  if (!ensureAuthorized()) return;
  void loadForums();
});
</script>

<style lang="scss" scoped>
.field-error {
  display: block;
  margin-top: 8rpx;
  color: $uni-color-error;
  font-size: 26rpx;
}
.publish-page {
  min-height: 100vh;
}

.publish-scroll {
  min-height: 100vh;
  padding: 24rpx 24rpx 180rpx;
  box-sizing: border-box;
}

.section-card {
  @include section-shell;
  padding: 28rpx;
  margin-bottom: 24rpx;
}


.section-heading,
.field-heading,
.content-footer,
.submit-bar {
  display: flex;
}

.section-heading,
.field-heading,
.content-footer,
.submit-bar {
  justify-content: space-between;
  gap: 16rpx;
}

.section-title,
.section-subtitle,
.field-label,
.field-count,
.content-tip,
.content-count,
.submit-title,
.submit-desc {
  display: block;
}







.section-title {
  font-size: 32rpx;
  font-weight: 700;
  color: $uni-text-color;
}

.section-subtitle {
  margin-top: 8rpx;
  font-size: 22rpx;
  color: $uni-text-color-tertiary;
}

.field-block + .field-block {
  margin-top: 24rpx;
}

.info-grid {
  display: flex;
  flex-direction: column;
  gap: 18rpx;
  margin-top: 26rpx;
}

.field-surface {
  padding: 22rpx;
  border-radius: 28rpx;
  background: linear-gradient(180deg, rgba(247, 249, 255, 0.98) 0%, rgba(241, 245, 255, 0.92) 100%);
}





.field-label {
  font-size: 26rpx;
  font-weight: 700;
  color: $uni-text-color;
}

.field-heading {
  align-items: center;
  margin-bottom: 18rpx;
}

.field-count,
.content-count {
  font-size: 22rpx;
  color: $campus-secondary;
}

.picker-input,
.text-input,
.text-area {
  width: 100%;
  padding: 22rpx 24rpx;
  border-radius: 26rpx;
  background: linear-gradient(180deg, #ffffff 0%, $campus-mist 100%);
  color: $uni-text-color;
  font-size: 24rpx;
  box-sizing: border-box;
  box-shadow: inset 0 0 0 2rpx rgba(90, 115, 255, 0.06);
}

.picker-input,
.text-area {
  margin-top: 18rpx;
}

.title-input-wrap {
  margin-top: 0;
  padding-top: 4rpx;
}

.title-input {
  height: 96rpx;
  padding-top: 0;
  padding-bottom: 0;
  line-height: 96rpx;
}

.picker-input {
  display: flex;
  align-items: center;
  justify-content: space-between;
}

.picker-main {
  flex: 1;
  min-width: 0;
}

.picker-value {
  display: block;
}

.picker-value {
  font-size: 24rpx;
  color: $uni-text-color;
}


.picker-arrow {
  color: $uni-text-color-tertiary;
  font-size: 24rpx;
}


.text-area {
  min-height: 300rpx;
  line-height: 1.8;
}


.content-footer {
  align-items: center;
  margin-top: 16rpx;
}

.content-tip {
  font-size: 22rpx;
  color: $uni-text-color-secondary;
}








.safe-area {
  height: 24rpx;
}

.submit-bar {
  position: fixed;
  left: 24rpx;
  right: 24rpx;
  bottom: 24rpx;
  align-items: center;
  padding: 18rpx 18rpx 18rpx 24rpx;
  border-radius: 28rpx;
  background: rgba(255, 255, 255, 0.94);
  box-shadow: $uni-shadow-base;
}

.submit-info {
  flex: 1;
  min-width: 0;
}

.submit-title {
  font-size: 28rpx;
  font-weight: 700;
  color: $uni-text-color;
}

.submit-desc {
  margin-top: 8rpx;
  font-size: 22rpx;
  color: $uni-text-color-secondary;
  @include text-ellipsis(1);
}

.publish-btn {
  display: flex;
  align-items: center;
  justify-content: center;
  min-width: 220rpx;
  height: 88rpx;
  padding: 0 28rpx;
  border-radius: 24rpx;
  background: $campus-ink;
  color: #ffffff;
  font-size: 26rpx;
  font-weight: 700;
  box-shadow: none;
}

.forum-sheet {
  padding: 28rpx 32rpx;
}

.sheet-header,
.sheet-option {
  display: flex;
  align-items: center;
  justify-content: space-between;
}

.sheet-header {
  gap: 16rpx;
}

.sheet-title,
.sheet-option-name,
.sheet-option-desc {
  display: block;
}

.sheet-title {
  font-size: 30rpx;
  font-weight: 700;
  color: $uni-text-color;
}


.sheet-close {
  width: 60rpx;
  height: 60rpx;
  border-radius: 18rpx;
  background: $uni-bg-color-grey;
  color: $uni-text-color-secondary;
  font-size: 36rpx;
  line-height: 60rpx;
  text-align: center;
  flex-shrink: 0;
}

.sheet-list { margin-top: 12rpx; max-height: 52vh; }
.sheet-option + .sheet-option { margin-top: 12rpx; }

.sheet-option {
  gap: 18rpx;
  padding: 22rpx 20rpx;
  border-radius: 24rpx;
  background: linear-gradient(180deg, #ffffff 0%, $campus-mist 100%);
  box-shadow: inset 0 0 0 2rpx rgba(90, 115, 255, 0.06);
}

.sheet-option.active {
  box-shadow: inset 0 0 0 2rpx rgba(75, 107, 251, 0.22);
  background: linear-gradient(180deg, rgba(244, 247, 255, 0.98) 0%, rgba(236, 241, 255, 0.98) 100%);
}

.sheet-option-main {
  flex: 1;
  min-width: 0;
}

.sheet-option-name {
  font-size: 26rpx;
  font-weight: 700;
  color: $uni-text-color;
}

.sheet-option-desc {
  margin-top: 8rpx;
  font-size: 21rpx;
  line-height: 1.5;
  color: $uni-text-color-secondary;
}

.sheet-option-check {
  width: 40rpx;
  height: 40rpx;
  border-radius: 50%;
  background: rgba(75, 107, 251, 0.12);
  color: $campus-secondary;
  font-size: 24rpx;
  line-height: 40rpx;
  text-align: center;
  flex-shrink: 0;
}
</style>
