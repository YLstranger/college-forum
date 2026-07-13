<template>
  <view class="publish-page">
    <view class="publish-scroll">
      <view class="hero-card">
        <view class="hero-top">
          <view>
            <text class="hero-title">发布帖子</text>
            <text class="hero-subtitle">先把内容说明白，再选择合适的板块发布，当前版本已经接通真实发帖接口。</text>
          </view>
          <view class="hero-badge">{{ titleCount }}/40</view>
        </view>

        <view class="hero-tags">
          <view class="hero-tag">校园日常</view>
          <view class="hero-tag">课程互助</view>
          <view class="hero-tag">二手交易</view>
          <view class="hero-tag">社团活动</view>
        </view>
      </view>

      <view class="section-card">
        <view class="section-heading">
          <view>
            <text class="section-title">帖子信息</text>
            <text class="section-subtitle">标题和板块会决定内容先被哪些同学看到</text>
          </view>
        </view>

        <view class="info-grid">
          <view class="field-block field-surface">
            <view class="field-caption">
              <text class="field-kicker">基础设置</text>
              <text class="field-tip">默认折叠</text>
            </view>
            <text class="field-label">发布板块</text>
            <view class="picker-input" @click="openForumSheet">
              <view class="picker-main">
                <text class="picker-value">{{ currentForumName }}</text>
                <text class="picker-hint">点击选择具体板块</text>
              </view>
              <text class="picker-arrow">></text>
            </view>
          </view>

          <view class="field-block field-surface">
            <view class="field-caption">
              <text class="field-kicker">内容摘要</text>
              <text class="field-tip">控制在 40 字内</text>
            </view>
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
          </view>
        </view>
      </view>

      <view class="section-card">
        <view class="section-heading">
          <view>
            <text class="section-title">正文内容</text>
            <text class="section-subtitle">写清楚背景、诉求或者想交流的重点</text>
          </view>
          <view class="tone-pill">建议真诚表达</view>
        </view>

        <textarea
          v-model="form.content"
          class="text-area"
          maxlength="1000"
          auto-height
          placeholder="比如：事情背景、时间地点、你已经尝试过什么、希望大家怎么帮助你。"
        />

        <view class="content-footer">
          <text class="content-tip">提交后默认进入待审核状态</text>
          <text class="content-count">{{ contentCount }}/1000</text>
        </view>
      </view>

      <view class="section-card">
        <view class="section-heading">
          <view>
            <text class="section-title">发布建议</text>
            <text class="section-subtitle">先检查一遍，能显著降低被打回的概率</text>
          </view>
        </view>

        <view class="check-list">
          <view class="check-item">
            <view class="check-dot check-blue"></view>
            <text class="check-text">标题尽量带具体对象，不要只写“求助”“急问”这类泛化词。</text>
          </view>
          <view class="check-item">
            <view class="check-dot check-orange"></view>
            <text class="check-text">正文说明前因后果，别人更容易给出有效回复。</text>
          </view>
          <view class="check-item">
            <view class="check-dot check-green"></view>
            <text class="check-text">当前页面先聚焦文本发帖，图片上传和草稿箱后续继续接入。</text>
          </view>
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

    <view v-if="forumSheetVisible" class="sheet-mask" @click="closeForumSheet"></view>
    <view v-if="forumSheetVisible" class="forum-sheet">
      <view class="sheet-header">
        <view>
          <text class="sheet-title">选择发布板块</text>
          <text class="sheet-subtitle">默认先展示常用板块，展开后可查看全部</text>
        </view>
        <view class="sheet-close" @click="closeForumSheet">×</view>
      </view>

      <view class="sheet-list">
        <view
          v-for="item in forums"
          :key="item.id"
          class="sheet-option"
          :class="{ active: item.id === form.forumId }"
          @click="selectForum(item)"
        >
          <view class="sheet-option-main">
            <text class="sheet-option-name">{{ item.forumName }}</text>
            <text class="sheet-option-desc">{{ item.description || "适合发布相关主题内容" }}</text>
          </view>
          <view class="sheet-option-check">{{ item.id === form.forumId ? "✓" : "" }}</view>
        </view>
      </view>
    </view>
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
const forumSheetVisible = ref(false);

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
  forumSheetVisible.value = true;
};

const closeForumSheet = () => {
  forumSheetVisible.value = false;
};

const selectForum = (item: ForumItem) => {
  form.forumId = item.id;
  forumSheetVisible.value = false;
};

const submitPost = async () => {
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
.publish-page {
  min-height: 100vh;
}

.publish-scroll {
  min-height: 100vh;
  padding: 24rpx 24rpx 180rpx;
  box-sizing: border-box;
}

.hero-card,
.section-card {
  @include section-shell;
  padding: 28rpx;
  margin-bottom: 24rpx;
}

.hero-card {
  background:
    radial-gradient(circle at top right, rgba(255, 255, 255, 0.34), transparent 28%),
    linear-gradient(145deg, rgba(75, 107, 251, 0.96) 0%, rgba(143, 211, 255, 0.88) 100%);
  color: #ffffff;
}

.hero-top,
.hero-tags,
.section-heading,
.field-heading,
.content-footer,
.submit-bar {
  display: flex;
}

.hero-top,
.section-heading,
.field-heading,
.content-footer,
.submit-bar {
  justify-content: space-between;
  gap: 16rpx;
}

.hero-title,
.hero-subtitle,
.section-title,
.section-subtitle,
.field-label,
.field-count,
.content-tip,
.content-count,
.submit-title,
.submit-desc,
.check-text {
  display: block;
}

.hero-title {
  font-size: 40rpx;
  font-weight: 700;
}

.hero-subtitle {
  margin-top: 12rpx;
  font-size: 24rpx;
  line-height: 1.7;
  color: rgba(255, 255, 255, 0.88);
}

.hero-badge,
.hero-tag,
.tone-pill {
  border-radius: 999rpx;
}

.hero-badge {
  flex-shrink: 0;
  height: fit-content;
  padding: 12rpx 18rpx;
  background: rgba(255, 255, 255, 0.18);
  font-size: 22rpx;
}

.hero-tags {
  flex-wrap: wrap;
  gap: 12rpx;
  margin-top: 24rpx;
}

.hero-tag {
  padding: 10rpx 18rpx;
  background: rgba(255, 255, 255, 0.16);
  font-size: 22rpx;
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

.field-caption {
  display: flex;
  align-items: center;
  justify-content: space-between;
  margin-bottom: 18rpx;
}

.field-kicker,
.field-tip {
  display: block;
  font-size: 20rpx;
}

.field-kicker {
  color: $campus-secondary;
  font-weight: 600;
}

.field-tip {
  color: $uni-text-color-tertiary;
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

.picker-value,
.picker-hint {
  display: block;
}

.picker-value {
  font-size: 24rpx;
  color: $uni-text-color;
}

.picker-hint {
  margin-top: 8rpx;
  font-size: 20rpx;
  color: $uni-text-color-tertiary;
}

.picker-arrow {
  color: $uni-text-color-tertiary;
  font-size: 24rpx;
}

.forum-option-check {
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

.text-area {
  min-height: 300rpx;
  line-height: 1.8;
}

.tone-pill {
  height: fit-content;
  padding: 10rpx 16rpx;
  background: rgba(75, 107, 251, 0.1);
  color: $campus-secondary;
  font-size: 20rpx;
}

.content-footer {
  align-items: center;
  margin-top: 16rpx;
}

.content-tip {
  font-size: 22rpx;
  color: $uni-text-color-secondary;
}

.check-list {
  display: flex;
  flex-direction: column;
  gap: 16rpx;
  margin-top: 22rpx;
}

.check-item {
  display: flex;
  align-items: flex-start;
  gap: 16rpx;
  padding: 22rpx 20rpx;
  border-radius: 24rpx;
  background: $uni-bg-color-grey;
}

.check-dot {
  width: 16rpx;
  height: 16rpx;
  margin-top: 10rpx;
  border-radius: 50%;
  flex-shrink: 0;
}

.check-blue {
  background: $campus-secondary;
}

.check-orange {
  background: $campus-primary;
}

.check-green {
  background: $campus-accent;
}

.check-text {
  flex: 1;
  font-size: 24rpx;
  line-height: 1.7;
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
  background: linear-gradient(135deg, $campus-primary 0%, $uni-color-primary-light 100%);
  color: #ffffff;
  font-size: 26rpx;
  font-weight: 700;
  box-shadow: 0 18rpx 34rpx rgba(255, 111, 97, 0.24);
}

.sheet-mask {
  position: fixed;
  inset: 0;
  background: rgba(20, 26, 48, 0.38);
  z-index: 70;
}

.forum-sheet {
  position: fixed;
  left: 20rpx;
  right: 20rpx;
  bottom: 20rpx;
  z-index: 71;
  padding: 28rpx;
  border-radius: 32rpx;
  background: rgba(255, 255, 255, 0.98);
  box-shadow: 0 24rpx 50rpx rgba(34, 50, 94, 0.18);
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
.sheet-subtitle,
.sheet-option-name,
.sheet-option-desc,
.sheet-toggle-text {
  display: block;
}

.sheet-title {
  font-size: 30rpx;
  font-weight: 700;
  color: $uni-text-color;
}

.sheet-subtitle {
  margin-top: 8rpx;
  font-size: 22rpx;
  color: $uni-text-color-tertiary;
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

.sheet-list {
  margin-top: 24rpx;
  display: flex;
  flex-direction: column;
  gap: 14rpx;
  max-height: 520rpx;
  overflow-y: auto;
}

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
