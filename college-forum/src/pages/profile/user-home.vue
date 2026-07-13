<template>
  <page-meta page-style="background-color: #f7f8ff;"></page-meta>

  <view class="user-home-page">
    <view class="hero-card">
      <view class="hero-mask"></view>

      <view class="hero-more-btn" @click="showMoreActions">
        <text class="hero-more-text">•••</text>
      </view>

      <view class="hero-main">
        <view class="hero-content">
          <!-- 左侧头像 + 用户信息 -->
          <view class="user-row">
            <image
                v-if="profile.avatarUrl || profile.avatar"
                :src="profile.avatarUrl || profile.avatar"
                mode="aspectFill"
                class="user-avatar"
            />
            <view v-else class="user-avatar avatar-fallback">{{ userInitial }}</view>

            <view class="user-info">
              <text class="user-name">{{ profile.nickName || profile.username }}</text>
              <text class="user-id">@{{ profile.username }}</text>

              <view class="bio-row" @click="openBioPopup">
                <text class="user-bio">{{ displayBio }}</text>
              </view>
            </view>
          </view>

          <!-- 右侧关注 / 私信 -->
          <view class="hero-actions">
            <view class="hero-action follow" :class="{ active: followed, spin: followSpin, loading: followLoading }" @click="toggleFollow">
              <view v-if="followLoading || followSpin" class="follow-spinner"></view>
              <text class="hero-action-text">
                {{ followLoading ? "处理中" : followed ? "已关注" : "+ 关注" }}
              </text>
            </view>

            <view class="hero-action message" @click="openDirectMessage">
              <text class="hero-action-text">私信</text>
            </view>
          </view>
        </view>
      </view>
    </view>

    <view class="section-card">
      <view class="section-head">
        <view>
          <text class="section-title">TA 的帖子</text>
          <text class="section-subtitle">共 {{ profile.postCount || posts.length }} 篇公开内容</text>
        </view>
      </view>

      <view v-if="posts.length" class="content-list">
        <view v-for="item in posts" :key="item.id" class="post-card" @click="goPostDetail(item.id)">
          <view class="post-top">
            <text class="post-forum">{{ item.forumName || "校园论坛" }}</text>
            <text class="post-time">{{ formatTime(item.createTime) }}</text>
          </view>
          <text class="post-title">{{ item.title }}</text>
          <text class="post-summary">{{ item.content }}</text>
          <view class="post-meta">
            <text class="post-meta-item">{{ item.viewCount }} 浏览</text>
            <text class="post-meta-dot">·</text>
            <text class="post-meta-item">{{ item.likeCount }} 点赞</text>
            <text class="post-meta-dot">·</text>
            <text class="post-meta-item">{{ item.commentCount }} 评论</text>
          </view>
        </view>
      </view>

      <view v-else class="empty-panel">
        <text class="empty-title">暂时还没有内容</text>
        <text class="empty-desc">这个同学还没有公开发布帖子。</text>
      </view>
    </view>

    <view v-if="bioPopupVisible" class="bio-popup-mask" @click="closeBioPopup">
      <view class="bio-popup-card" @click.stop>
        <view class="bio-popup-head">
          <text class="bio-popup-title">个人简介</text>
          <text class="bio-popup-close" @click="closeBioPopup">关闭</text>
        </view>
        <text class="bio-popup-content">{{ profile.bio || "这个同学还没有填写个人简介。" }}</text>
      </view>
    </view>
  </view>
</template>

<script setup lang="ts">
import {computed, ref} from "vue";
import {onLoad, onShow} from "@dcloudio/uni-app";
import {currentUserApi, followUserApi, unfollowUserApi, type UserProfile, userProfileApi} from "@/api/user";
import {type PostItem, postListApi} from "@/api/post";
import {ensureAuthorized} from "@/utils/auth";

const PROFILE_TAB = "/pages/profile/index";

const userId = ref("");
const canLoad = ref(false);
const followed = ref(false);
const followLoading = ref(false);
const followSpin = ref(false);
const bioPopupVisible = ref(false);

const profile = ref<UserProfile>({
  id: "",
  username: "",
  nickName: "校园同学",
  avatar: "",
  avatarUrl: "",
  bio: "",
  college: "",
  grade: "",
  major: "",
  followed: false,
  fans: 0,
  following: 0,
  postCount: 0,
});

const posts = ref<PostItem[]>([]);

const userInitial = computed(() => {
  const name = profile.value.nickName || profile.value.username || "U";
  return name.slice(0, 1).toUpperCase();
});

const displayBio = computed(() => {
  return profile.value.bio || "这个同学还没有填写个人简介。";
});

const decode = (value?: string | string[]) => {
  if (!value) return "";
  const raw = Array.isArray(value) ? value[0] : value;
  try {
    return decodeURIComponent(raw);
  } catch {
    return raw;
  }
};

const formatTime = (value?: string) => {
  if (!value) return "";
  return value.replace("T", " ").slice(0, 16);
};

const checkSelfAndPrepare = async () => {
  if (!userId.value || !ensureAuthorized()) return false;
  const currentUserRes = await currentUserApi();
  const currentUserId = currentUserRes.data.result.id;
  if (currentUserId === userId.value) {
    uni.switchTab({ url: PROFILE_TAB });
    return false;
  }
  canLoad.value = true;
  return true;
};

const loadProfile = async () => {
  const res = await userProfileApi(userId.value);
  profile.value = res.data.result;
  followed.value = Boolean(res.data.result.followed);
};

const loadPosts = async () => {
  const res = await postListApi({
    pageNum: 1,
    pageSize: 20,
    authorId: userId.value,
    sort: "latest",
  });
  posts.value = res.data.result?.items || [];
};

const loadData = async () => {
  if (!canLoad.value) return;
  await Promise.all([loadProfile(), loadPosts()]);
};

const triggerFollowSpin = () => {
  followSpin.value = true;
  setTimeout(() => {
    followSpin.value = false;
  }, 700);
};

const toggleFollow = async () => {
  if (!userId.value || followLoading.value || !ensureAuthorized()) return;
  if (followed.value) {
    uni.showModal({
      title: "取消关注",
      content: "取消关注后将不再接收对方动态，是否继续？",
      confirmColor: "#6372f2",
      success: async (res) => {
        if (!res.confirm) return;
        followLoading.value = true;
        try {
          await unfollowUserApi(userId.value);
          followed.value = false;
          profile.value.followed = false;
          profile.value.fans = Math.max(profile.value.fans - 1, 0);
          triggerFollowSpin();
        } finally {
          followLoading.value = false;
        }
      },
    });
    return;
  }
  followLoading.value = true;
  try {
    await followUserApi(userId.value);
    followed.value = true;
    profile.value.followed = true;
    profile.value.fans += 1;
    triggerFollowSpin();
  } finally {
    followLoading.value = false;
  }
};

const openMessage = () => {
  uni.showToast({ title: "私信功能后续接入", icon: "none" });
};

const openDirectMessage = () => {
  if (!profile.value.id) return;
  const name = profile.value.nickName || profile.value.username || "Campus Friend";
  const major = profile.value.major || "";
  uni.navigateTo({
    url: `/pages/chat/detail?targetUserId=${profile.value.id}&name=${encodeURIComponent(name)}&major=${encodeURIComponent(major)}`,
  });
};

const showMoreActions = () => {
  uni.showActionSheet({
    itemList: ["举报用户", "屏蔽动态"],
  });
};

const openBioPopup = () => {
  bioPopupVisible.value = true;
};

const closeBioPopup = () => {
  bioPopupVisible.value = false;
};

const goPostDetail = (id: string) => {
  uni.navigateTo({ url: `/pages/post/detail?id=${id}` });
};

onLoad(async (options) => {
  userId.value = decode(options?.userId);
  const canContinue = await checkSelfAndPrepare();
  if (!canContinue) return;
  await loadData();
});

onShow(() => {
  if (!canLoad.value) return;
  void loadData();
});
</script>

<style lang="scss" scoped>
.user-home-page {
  min-height: 100vh;
  padding: calc(var(--status-bar-height) + 18rpx) 24rpx 32rpx;
  background: #f7f8ff;
}

.hero-card,
.section-card {
  @include section-shell;
}

.hero-card {
  position: relative;
  overflow: hidden;
  min-height: 306rpx;
  background: linear-gradient(
          135deg,
          rgba(76, 103, 246, 0.96) 0%,
          rgba(124, 136, 255, 0.92) 56%,
          rgba(255, 159, 132, 0.9) 100%
  );
  box-shadow: 0 22rpx 46rpx rgba(83, 101, 224, 0.2);
}

.hero-mask {
  position: absolute;
  inset: 0;
  background:
      radial-gradient(circle at 18% 16%, rgba(255, 255, 255, 0.18), transparent 26%),
      radial-gradient(circle at 88% 86%, rgba(255, 220, 196, 0.24), transparent 30%),
      radial-gradient(circle at 56% 10%, rgba(255, 255, 255, 0.1), transparent 24%);
}

/* 右上角更多按钮 */
.hero-more-btn {
  position: absolute;
  top: 16rpx;
  right: 22rpx;
  z-index: 3;
  width: 52rpx;
  height: 36rpx;
  display: flex;
  align-items: center;
  justify-content: center;
}

.hero-more-text {
  display: block;
  font-size: 26rpx;
  line-height: 36rpx;
  letter-spacing: 4rpx;
  color: rgba(255, 255, 255, 0.92);
  text-align: center;
}

/* 这里通过 padding-top 把头像和信息整体往下移动 */
.hero-main {
  position: relative;
  z-index: 1;
  padding: 62rpx 26rpx 34rpx;
  color: #ffffff;
}

/* 顶部核心布局：左侧信息，右侧关注/私信 */
.hero-content {
  display: flex;
  align-items: center;
  justify-content: space-between;
  gap: 18rpx;
}

.user-row,
.hero-actions,
.bio-row,
.section-head,
.post-top,
.post-meta,
.bio-popup-head {
  display: flex;
}

.section-head,
.post-top,
.bio-popup-head {
  justify-content: space-between;
}

.user-row {
  flex: 1;
  min-width: 0;
  align-items: center;
  gap: 18rpx;
}

.user-avatar,
.avatar-fallback {
  width: 132rpx;
  height: 132rpx;
  border-radius: 38rpx;
  flex-shrink: 0;
  border: 3rpx solid rgba(255, 255, 255, 0.44);
  box-shadow: 0 10rpx 26rpx rgba(32, 43, 120, 0.18);
}

.avatar-fallback {
  align-items: center;
  justify-content: center;
  background: rgba(255, 255, 255, 0.18);
  font-size: 38rpx;
  font-weight: 700;
}

.user-info {
  flex: 1;
  min-width: 0;
}

.user-name,
.user-id,
.user-bio,
.section-title,
.section-subtitle,
.post-title,
.post-summary,
.post-meta-item,
.post-meta-dot,
.empty-title,
.empty-desc,
.bio-popup-title,
.bio-popup-close,
.bio-popup-content {
  display: block;
}

.user-name {
  font-size: 42rpx;
  font-weight: 800;
  line-height: 1.08;
  letter-spacing: 1rpx;
  color: #ffffff;
}

.user-id {
  margin-top: 10rpx;
  font-size: 23rpx;
  color: rgba(255, 255, 255, 0.78);
}

.bio-row {
  width: 100%;
  margin-top: 15rpx;
}

.user-bio {
  width: 100%;
  overflow: hidden;
  font-size: 24rpx;
  line-height: 1.45;
  color: rgba(255, 255, 255, 0.92);
  display: -webkit-box;
  -webkit-line-clamp: 1;
  -webkit-box-orient: vertical;
}

/* 关注 / 私信：放到信息展示同一行右侧 */
.hero-actions {
  width: 118rpx;
  flex-shrink: 0;
  display: flex;
  flex-direction: column;
  gap: 10rpx;
  align-items: stretch;
  justify-content: center;
  margin-top: 12rpx;
}

.hero-action {
  width: 118rpx;
  height: 48rpx;
  box-sizing: border-box;
  border-radius: 24rpx;
  display: flex;
  align-items: center;
  justify-content: center;
  padding: 0;
}

.hero-action-text {
  display: block;
  width: 100%;
  height: 48rpx;
  line-height: 48rpx;
  text-align: center;
  font-size: 22rpx;
  font-weight: 700;
  white-space: nowrap;
}

.hero-action.follow {
  background: rgba(255, 255, 255, 0.94);
  color: #6372f2;
  box-shadow: 0 8rpx 18rpx rgba(76, 91, 211, 0.16);
}

.hero-action.follow.active {
  background: rgba(255, 255, 255, 0.98);
  color: #4f61ea;
}

.hero-action.message {
  background: rgba(255, 255, 255, 0.1);
  color: rgba(255, 255, 255, 0.96);
  border: 1rpx solid rgba(255, 255, 255, 0.28);
}

.hero-action.primary {
  background: rgba(255, 255, 255, 0.95);
  color: #6372f2;
  box-shadow:
      0 10rpx 22rpx rgba(76, 91, 211, 0.2),
      inset 0 -2rpx 6rpx rgba(118, 129, 255, 0.08);
}

.hero-action.ghost {
  background: rgba(255, 255, 255, 0.13);
  color: rgba(255, 255, 255, 0.96);
  border: 1rpx solid rgba(255, 255, 255, 0.24);
  box-shadow: inset 0 1rpx 8rpx rgba(255, 255, 255, 0.12);
}

.action-plus {
  font-size: 30rpx;
  line-height: 1;
  margin-top: -2rpx;
}

.action-message {
  font-size: 22rpx;
  line-height: 1;
}

.follow-spinner {
  width: 24rpx;
  height: 24rpx;
  margin-right: 8rpx;
  border-radius: 50%;
  border: 3rpx solid rgba(79, 97, 234, 0.18);
  border-top-color: rgba(79, 97, 234, 0.96);
  animation: follow-spin 1.15s linear infinite;
}

@keyframes follow-spin {
  0% {
    transform: rotate(0deg);
  }
  100% {
    transform: rotate(360deg);
  }
}

.section-card {
  padding: 28rpx;
  margin-top: 24rpx;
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

.content-list {
  display: flex;
  flex-direction: column;
  gap: 18rpx;
  margin-top: 22rpx;
}

.post-card {
  padding: 22rpx;
  border-radius: 26rpx;
  background: linear-gradient(180deg, #ffffff 0%, $campus-mist 100%);
  box-shadow: inset 0 0 0 1rpx rgba(233, 238, 255, 0.92);
}

.post-forum,
.post-time {
  font-size: 20rpx;
}

.post-forum {
  padding: 8rpx 14rpx;
  border-radius: 999rpx;
  background: rgba(255, 111, 97, 0.1);
  color: $campus-primary;
}

.post-time {
  color: $uni-text-color-tertiary;
}

.post-title {
  margin-top: 16rpx;
  font-size: 28rpx;
  font-weight: 700;
  color: $uni-text-color;
}

.post-summary {
  margin-top: 10rpx;
  font-size: 22rpx;
  line-height: 1.72;
  color: $uni-text-color-secondary;
}

.post-meta {
  align-items: center;
  gap: 8rpx;
  margin-top: 14rpx;
}

.post-meta-item,
.post-meta-dot {
  font-size: 20rpx;
  color: $uni-text-color-tertiary;
}

.empty-panel {
  padding: 52rpx 0 28rpx;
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

.bio-popup-mask {
  position: fixed;
  inset: 0;
  z-index: 40;
  display: flex;
  align-items: center;
  justify-content: center;
  padding: 0 36rpx;
  background: rgba(15, 23, 42, 0.34);
}

.bio-popup-card {
  width: 100%;
  padding: 28rpx;
  border-radius: 30rpx;
  background: #ffffff;
  box-shadow: 0 24rpx 48rpx rgba(31, 36, 64, 0.16);
}

.bio-popup-title {
  font-size: 30rpx;
  font-weight: 700;
  color: $uni-text-color;
}

.bio-popup-close {
  font-size: 22rpx;
  color: $campus-secondary;
}

.bio-popup-content {
  margin-top: 22rpx;
  font-size: 24rpx;
  line-height: 1.8;
  color: $uni-text-color-secondary;
}
</style>
