<template>
  <page-meta page-style="background-color: #f7f8ff;"></page-meta>
  <view class="profile-page">
    <view v-if="user" class="profile-content">
      <view class="hero-card">
        <image v-if="user.backgroundUrl" :src="user.backgroundUrl" mode="aspectFill" class="hero-bg" />
        <view class="hero-mask"></view>

        <view class="hero-main">
          <view class="hero-header">
            <view class="user-row">
              <image
                v-if="user.avatarUrl || user.avatar"
                :src="user.avatarUrl || user.avatar"
                mode="aspectFill"
                class="user-avatar"
              />
              <view v-else class="user-avatar avatar-fallback">{{ userInitial }}</view>

              <view class="user-info">
                <view class="user-topline">
                  <view class="user-maintext">
                    <text class="user-name">{{ user.nickName || user.username }}</text>
                    <text class="user-id">@{{ user.username }}</text>
                  </view>
                  <view class="bio-edit-btn" @click="openBioEditor">编辑简介</view>
                </view>

                <text class="user-bio">{{ user.bio || "这个同学还没有填写个人简介。" }}</text>

                <view class="identity-group">
                  <view v-if="profileCollege" class="identity-chip">
                    <text class="chip-value">{{ profileCollege }}</text>
                  </view>
                  <view v-if="profileMajor" class="identity-chip">
                    <text class="chip-value">{{ profileMajor }}</text>
                  </view>
                  <view v-if="profileGrade" class="identity-chip">
                    <text class="chip-value">{{ profileGrade }}</text>
                  </view>
                </view>
              </view>
            </view>
          </view>

          <view class="hero-stats">
            <view class="hero-stat" @click="goFans">
              <text class="hero-value">{{ user.fans }}</text>
              <text class="hero-label">粉丝</text>
            </view>
            <view class="hero-stat" @click="goFollowing">
              <text class="hero-value">{{ user.following }}</text>
              <text class="hero-label">关注</text>
            </view>
            <view class="hero-stat" @click="goReceivedLikes">
              <text class="hero-value">{{ user.likes }}</text>
              <text class="hero-label">获赞</text>
            </view>
          </view>
        </view>
      </view>

      <view class="entry-grid entry-grid-three">
        <view class="entry-card" @click="goLikes">
          <view class="entry-icon-shell entry-icon-shell-yellow">
            <view class="entry-icon">
              <image :src="likeThumbIcon" mode="aspectFit" class="entry-icon-image" />
            </view>
          </view>
          <text class="entry-name">点赞</text>
        </view>

        <view class="entry-card" @click="goCollections">
          <view class="entry-icon-shell entry-icon-shell-coral">
            <view class="entry-icon">
              <image :src="favoriteBookmarkIcon" mode="aspectFit" class="entry-icon-image" />
            </view>
          </view>
          <text class="entry-name">收藏</text>
        </view>

        <view class="entry-card" @click="goHistory">
          <view class="entry-icon-shell entry-icon-shell-blue">
            <view class="entry-icon">
              <image :src="historyClockIcon" mode="aspectFit" class="entry-icon-image" />
            </view>
          </view>
          <text class="entry-name">浏览历史</text>
        </view>
      </view>

      <view class="section-card">
        <view class="section-heading">
          <view>
            <text class="section-title">我的帖子</text>
            <text class="section-subtitle">最近发布的内容都会收在这里</text>
          </view>
          <text class="section-action" @click="goPublish">发布新帖</text>
        </view>

        <view v-if="posts.length" class="post-list">
          <PostCard
            v-for="item in visiblePosts"
            :key="item.id"
            :item="item"
            :time-text="formatDate(item.createTime)"
            @click="goDetail(item.id)"
          />

          <view v-if="hasMorePosts" class="post-fold-toggle" @click="togglePostFold">
            <text class="post-fold-text">{{ postExpanded ? "收起帖子" : `展开更多（${posts.length - 2}）` }}</text>
          </view>
        </view>

        <view v-else class="empty-panel">
          <text class="empty-title">你还没有发布内容</text>
          <text class="empty-desc">可以先发第一篇帖子，把个人主页慢慢充实起来。</text>
        </view>
      </view>

      <view class="tool-list">
        <view class="tool-list-card">
          <view class="tool-list-item" @click="showAboutUs">
            <view class="tool-list-main">
              <view class="tool-list-icon tool-list-icon-about">
                <text class="iconfont tool-list-glyph icon-a-AboutUs"></text>
              </view>
              <text class="tool-list-title">关于我们</text>
            </view>
            <text class="tool-list-arrow">></text>
          </view>
        </view>

        <view class="tool-list-card">
          <view class="tool-list-item" @click="goSettings">
            <view class="tool-list-main">
              <view class="tool-list-icon tool-list-icon-settings">
                <text class="iconfont tool-list-glyph icon-setting"></text>
              </view>
              <text class="tool-list-title">设置</text>
            </view>
            <text class="tool-list-arrow">></text>
          </view>
        </view>
      </view>
    </view>

    <view v-else class="empty-shell">
      <view class="section-card empty-card">
        <text class="empty-title">个人信息加载失败</text>
        <text class="empty-desc">请重新进入页面，或者重新登录后再试。</text>
      </view>
    </view>

    <view v-if="bioEditorVisible" class="editor-mask" @click="closeBioEditor">
      <view class="editor-panel" @click.stop>
        <view class="editor-head">
          <text class="editor-title">修改个人简介</text>
          <text class="editor-close" @click="closeBioEditor">取消</text>
        </view>
        <textarea
          v-model="bioDraft"
          class="editor-textarea"
          maxlength="100"
          placeholder="写一句介绍自己吧"
        ></textarea>
        <view class="editor-footer">
          <text class="editor-count">{{ bioDraft.length }}/100</text>
          <view class="editor-submit" :class="{ disabled: bioSaving }" @click="submitBio">
            {{ bioSaving ? "保存中..." : "保存" }}
          </view>
        </view>
      </view>
    </view>
  </view>
</template>

<script setup lang="ts">
import {computed, ref} from "vue";
import {onShow} from "@dcloudio/uni-app";
import {type CurrentUser, currentUserApi, updateUserBioApi} from "@/api/user";
import {myPostListApi, type PostItem} from "@/api/post";
import {ensureAuthorized} from "@/utils/auth";
import PostCard from "@/components/PostCard.vue";
import favoriteBookmarkIcon from "@/static/profile/favorite_bookmark_icon.png";
import historyClockIcon from "@/static/profile/history_clock_icon.png";
import likeThumbIcon from "@/static/profile/like_thumb_icon.png";

const user = ref<CurrentUser | null>(null);
const posts = ref<PostItem[]>([]);
const bioEditorVisible = ref(false);
const bioSaving = ref(false);
const bioDraft = ref("");
const postExpanded = ref(false);

const userInitial = computed(() => {
  const name = user.value?.nickName || user.value?.username || "U";
  return name.slice(0, 1).toUpperCase();
});

const parsedMajorParts = computed(() => {
  const majorText = (user.value?.major || "").replace(/\s+/g, " ").trim();
  if (!majorText) {
    return { grade: "", major: "校园认证" };
  }
  const parts = majorText.split(/\s*[·|/]\s*/).filter(Boolean);
  if (parts.length >= 2) {
    return {
      grade: parts[0],
      major: parts.slice(1).join(" / "),
    };
  }
  return {
    grade: user.value?.grade || "",
    major: majorText,
  };
});

const profileCollege = computed(() => user.value?.college || "");
const profileGrade = computed(() => parsedMajorParts.value.grade || user.value?.grade || "");
const profileMajor = computed(() => parsedMajorParts.value.major || user.value?.major || "校园认证");
const hasMorePosts = computed(() => posts.value.length > 2);
const visiblePosts = computed(() => (postExpanded.value ? posts.value : posts.value.slice(0, 2)));

const loadData = async () => {
  try {
    const [userRes, postRes] = await Promise.all([
      currentUserApi(),
      myPostListApi({ pageNum: 1, pageSize: 10, status: 2, sort: "latest" }),
    ]);
    user.value = userRes.data.result;
    posts.value = postRes.data.result.items;
    postExpanded.value = false;
  } catch {
    user.value = null;
    posts.value = [];
    postExpanded.value = false;
  }
};

const formatDate = (value: string) => value?.replace("T", " ").slice(0, 16) || "";

const goDetail = (id: string) => {
  uni.navigateTo({ url: `/pages/post/detail?id=${id}` });
};

const goPublish = () => {
  uni.navigateTo({ url: "/pages/publish/index" });
};

const goHistory = () => {
  uni.navigateTo({ url: "/pages/profile/history" });
};

const goFans = () => {
  uni.navigateTo({ url: "/pages/profile/fans" });
};

const goFollowing = () => {
  uni.navigateTo({ url: "/pages/profile/following" });
};

const goLikes = () => {
  uni.navigateTo({ url: "/pages/profile/likes" });
};

const goReceivedLikes = () => {
  uni.navigateTo({ url: "/pages/profile/receivedLikes" });
};

const goCollections = () => {
  uni.navigateTo({ url: "/pages/profile/collections" });
};

const togglePostFold = () => {
  postExpanded.value = !postExpanded.value;
};

const openBioEditor = () => {
  bioDraft.value = user.value?.bio || "";
  bioEditorVisible.value = true;
};

const closeBioEditor = () => {
  if (bioSaving.value) return;
  bioEditorVisible.value = false;
};

const submitBio = async () => {
  if (!user.value || bioSaving.value) return;
  try {
    bioSaving.value = true;
    await updateUserBioApi({ bio: bioDraft.value });
    user.value = {
      ...user.value,
      bio: bioDraft.value,
    };
    bioEditorVisible.value = false;
    uni.showToast({ title: "简介已更新", icon: "success" });
  } finally {
    bioSaving.value = false;
  }
};

const showAboutUs = () => {
  uni.showModal({
    title: "关于我们",
    content: "这是一个面向校园交流、分享与互动的论坛项目，持续围绕帖子、社交和消息体验进行完善。",
    showCancel: false,
    confirmText: "我知道了",
  });
};

const goSettings = () => {
  uni.navigateTo({ url: "/pages/settings/account" });
};

onShow(() => {
  if (!ensureAuthorized()) return;
  void loadData();
});
</script>

<style lang="scss" scoped>
.profile-page {
  min-height: 100vh;
  padding: calc(var(--status-bar-height) + 18rpx) 24rpx 30rpx;
  background: #f7f8ff;
}

.profile-content {
  display: flex;
  flex-direction: column;
  gap: 24rpx;
  min-height: calc(100vh - var(--status-bar-height) - 48rpx);
}

.hero-card,
.section-card {
  @include section-shell;
}

.hero-card {
  position: relative;
  min-height: 448rpx;
  overflow: hidden;
}

.hero-bg,
.hero-mask {
  position: absolute;
  inset: 0;
}

.hero-bg {
  width: 100%;
  height: 100%;
}

.hero-mask {
  background: linear-gradient(180deg, rgba(31, 36, 64, 0.12) 0%, rgba(31, 36, 64, 0.84) 100%),
    linear-gradient(135deg, rgba(255, 111, 97, 0.16) 0%, rgba(75, 107, 251, 0.22) 100%);
}

.hero-main {
  position: relative;
  z-index: 1;
  height: 100%;
  padding: 28rpx 28rpx 20rpx;
  color: #ffffff;
}

.hero-header,
.user-row,
.user-topline,
.user-maintext,
.hero-stats,
.section-heading,
.post-top,
.post-meta,
.editor-head,
.editor-footer {
  display: flex;
}

.hero-header,
.section-heading,
.post-top,
.editor-head,
.editor-footer {
  justify-content: space-between;
  gap: 16rpx;
}

.hero-header {
  align-items: flex-start;
}

.user-row {
  flex: 1;
  gap: 18rpx;
}

.user-avatar,
.avatar-fallback {
  width: 124rpx;
  height: 124rpx;
  margin-top: 12rpx;
  border-radius: 34rpx;
  flex-shrink: 0;
}

.avatar-fallback {
  display: flex;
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

.user-topline {
  align-items: center;
  justify-content: space-between;
  gap: 24rpx;
}

.user-maintext {
  flex: 1;
  min-width: 0;
  flex-direction: column;
}

.user-name,
.user-id,
.user-bio,
.hero-value,
.hero-label,
.section-title,
.section-subtitle,
.post-title,
.post-summary,
.empty-title,
.empty-desc,
.editor-title,
.editor-close,
.editor-count,
.chip-value,
.entry-name,
.setting-card-title,
.setting-card-desc,
.setting-card-arrow {
  display: block;
}

.user-name {
  font-size: 42rpx;
  font-weight: 700;
}

.user-id {
  margin-top: 8rpx;
  font-size: 22rpx;
  color: rgba(255, 255, 255, 0.76);
}

.user-bio {
  margin-top: 16rpx;
  font-size: 24rpx;
  line-height: 1.7;
  color: rgba(255, 255, 255, 0.88);
}

.identity-group {
  display: grid;
  grid-template-columns: repeat(3, 1fr);
  gap: 18rpx;
  margin-top: 18rpx;
  width: 100%;
}

.bio-edit-btn,
.identity-chip,
.section-action,
.editor-submit {
  border-radius: 999rpx;
}

.bio-edit-btn {
  flex-shrink: 0;
  padding: 14rpx 28rpx;
  background: rgba(255, 255, 255, 0.18);
  font-size: 28rpx;
  font-weight: 700;
  color: #ffffff;
}

.identity-chip {
  min-width: 0;
  padding: 10rpx 14rpx;
  background: rgba(255, 255, 255, 0.16);
  border: 1rpx solid rgba(255, 255, 255, 0.12);
  backdrop-filter: blur(10rpx);
  display: flex;
  align-items: center;
  justify-content: center;
}

.chip-value {
  min-width: 0;
  font-size: 20rpx;
  line-height: 1;
  font-weight: 600;
  color: #ffffff;
  @include text-ellipsis(1);
}

.hero-stats {
  gap: 16rpx;
  margin-top: 18rpx;
}

.hero-stat {
  flex: 1;
  padding: 20rpx 16rpx;
  border-radius: 24rpx;
  background: rgba(255, 255, 255, 0.14);
  text-align: center;
}

.hero-value {
  font-size: 34rpx;
  font-weight: 700;
}

.hero-label {
  margin-top: 8rpx;
  font-size: 22rpx;
  color: rgba(255, 255, 255, 0.78);
}

.entry-grid {
  display: grid;
  grid-template-columns: repeat(2, minmax(0, 1fr));
  gap: 18rpx;
}

.entry-grid-three {
  grid-template-columns: repeat(3, minmax(0, 1fr));
  gap: 14rpx;
}

.entry-card {
  @include section-shell;
  padding: 22rpx 12rpx 18rpx;
  border-radius: 28rpx;
  text-align: center;
}

.entry-icon-shell {
  position: relative;
  width: 92rpx;
  height: 92rpx;
  margin: 0 auto;
  border-radius: 30rpx;
  display: flex;
  align-items: center;
  justify-content: center;
}

.entry-icon-shell::before {
  content: "";
  position: absolute;
  inset: 10rpx;
  border-radius: 26rpx;
  opacity: 0.9;
  filter: blur(2rpx);
}

.entry-icon {
  width: 100%;
  height: 100%;
  display: flex;
  align-items: center;
  justify-content: center;
}

.entry-icon-shell-indigo {
  background: radial-gradient(circle at 50% 50%, rgba(110, 124, 255, 0.16) 0%, rgba(110, 124, 255, 0) 72%);
}

.entry-icon-shell-indigo::before {
  background: linear-gradient(135deg, rgba(115, 126, 255, 0.26) 0%, rgba(205, 214, 255, 0.12) 100%);
}

.entry-icon-shell-coral {
  background: radial-gradient(circle at 50% 50%, rgba(255, 145, 120, 0.14) 0%, rgba(255, 145, 120, 0) 72%);
}

.entry-icon-shell-coral::before {
  background: linear-gradient(135deg, rgba(255, 153, 129, 0.24) 0%, rgba(255, 201, 177, 0.1) 100%);
}

.entry-icon-shell-yellow {
  background: radial-gradient(circle at 50% 50%, rgba(255, 191, 83, 0.14) 0%, rgba(255, 191, 83, 0) 72%);
}

.entry-icon-shell-yellow::before {
  background: linear-gradient(135deg, rgba(255, 197, 91, 0.24) 0%, rgba(255, 230, 164, 0.1) 100%);
}

.entry-icon-shell-blue {
  background: radial-gradient(circle at 50% 50%, rgba(105, 136, 255, 0.14) 0%, rgba(105, 136, 255, 0) 72%);
}

.entry-icon-shell-blue::before {
  background: linear-gradient(135deg, rgba(112, 142, 255, 0.24) 0%, rgba(192, 212, 255, 0.1) 100%);
}

.entry-icon-image {
  position: relative;
  z-index: 1;
  width: 92%;
  height: 92%;
  display: block;
  filter: drop-shadow(0 10rpx 18rpx rgba(96, 111, 154, 0.08));
}

.entry-icon-image-published {
  width: 82%;
  height: 82%;
}

.entry-name {
  margin-top: 12rpx;
  font-size: 22rpx;
  font-weight: 700;
  color: $uni-text-color;
}

.section-card {
  padding: 28rpx;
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

.section-action {
  height: fit-content;
  padding: 10rpx 18rpx;
  background: rgba(255, 111, 97, 0.06);
  border: 1rpx solid rgba(255, 111, 97, 0.08);
  color: #ff8578;
  font-size: 22rpx;
}

.post-list {
  display: flex;
  flex-direction: column;
  gap: 18rpx;
  margin-top: 20rpx;
}

.post-fold-toggle {
  display: flex;
  justify-content: center;
  align-items: center;
  padding-top: 4rpx;
}

.post-fold-text {
  padding: 12rpx 24rpx;
  border-radius: 999rpx;
  background: rgba(255, 111, 97, 0.06);
  border: 1rpx solid rgba(255, 111, 97, 0.08);
  font-size: 22rpx;
  font-weight: 600;
  color: #ff8578;
}

.forum-chip {
  padding: 6rpx 12rpx;
  border-radius: 999rpx;
  background: rgba(255, 111, 97, 0.06);
  border: 1rpx solid rgba(255, 111, 97, 0.08);
  color: #ff8578;
  font-size: 20rpx;
}

.post-top-spacer {
  flex: 1;
}

.tool-list {
  display: flex;
  flex-direction: column;
  gap: 12rpx;
}

.tool-list-card {
  @include section-shell;
  overflow: hidden;
  border-radius: 24rpx;
}

.tool-list-item,
.tool-list-main {
  display: flex;
  align-items: center;
}

.tool-list-item {
  justify-content: space-between;
  gap: 20rpx;
  padding: 22rpx 22rpx;
}

.tool-list-main {
  min-width: 0;
  gap: 16rpx;
}

.tool-list-icon,
.tool-list-glyph,
.tool-list-title,
.tool-list-arrow {
  display: block;
}

.tool-list-icon {
  width: 42rpx;
  height: 42rpx;
  border-radius: 12rpx;
  flex-shrink: 0;
  display: flex;
  align-items: center;
  justify-content: center;
  box-shadow: inset 0 0 0 1rpx rgba(255, 255, 255, 0.44);
}

.tool-list-glyph {
  font-size: 24rpx;
  line-height: 1;
}

.tool-list-icon-about {
  color: #2f9adf;
  background: linear-gradient(180deg, rgba(47, 154, 223, 0.12) 0%, rgba(47, 154, 223, 0.2) 100%);
}

.tool-list-icon-settings {
  color: #6b76ff;
  background: linear-gradient(180deg, rgba(107, 118, 255, 0.12) 0%, rgba(107, 118, 255, 0.2) 100%);
}

.tool-list-title {
  font-size: 26rpx;
  font-weight: 600;
  color: $uni-text-color;
}

.tool-list-arrow {
  flex-shrink: 0;
  font-size: 26rpx;
  color: #c0c6d6;
}

.empty-panel {
  padding: 36rpx 24rpx 20rpx;
  text-align: center;
}

.empty-shell {
  min-height: calc(100vh - 48rpx);
  display: flex;
  align-items: center;
}

.empty-card {
  width: 100%;
  text-align: center;
}

.empty-title {
  font-size: 34rpx;
  font-weight: 700;
  color: $uni-text-color;
}

.empty-desc {
  margin-top: 12rpx;
  font-size: 24rpx;
  line-height: 1.7;
  color: $uni-text-color-secondary;
}

.editor-mask {
  position: fixed;
  inset: 0;
  z-index: 20;
  background: rgba(15, 23, 42, 0.32);
  display: flex;
  align-items: flex-end;
}

.editor-panel {
  width: 100%;
  padding: 28rpx 24rpx calc(28rpx + env(safe-area-inset-bottom));
  border-radius: 36rpx 36rpx 0 0;
  background: #ffffff;
  box-sizing: border-box;
}

.editor-head,
.editor-footer {
  align-items: center;
}

.editor-title {
  font-size: 30rpx;
  font-weight: 700;
  color: $uni-text-color;
}

.editor-close,
.editor-count {
  font-size: 22rpx;
  color: $uni-text-color-tertiary;
}

.editor-textarea {
  width: 100%;
  height: 220rpx;
  margin-top: 20rpx;
  padding: 20rpx;
  border-radius: 24rpx;
  background: #f7f8ff;
  box-sizing: border-box;
  font-size: 24rpx;
  line-height: 1.7;
  color: $uni-text-color;
}

.editor-footer {
  margin-top: 18rpx;
}

.editor-submit {
  padding: 16rpx 34rpx;
  background: linear-gradient(135deg, #ff7f73 0%, #6b76ff 100%);
  color: #ffffff;
  font-size: 24rpx;
  font-weight: 600;
}

.editor-submit.disabled {
  opacity: 0.68;
}
</style>
