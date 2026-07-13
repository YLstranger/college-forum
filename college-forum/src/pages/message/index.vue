<template>
  <page-meta
    page-style="background: radial-gradient(circle at top left, rgba(143, 211, 255, 0.34), transparent 28%), radial-gradient(circle at top right, rgba(255, 215, 146, 0.24), transparent 24%), linear-gradient(180deg, #f7f8ff 0%, #eef3ff 52%, #f8fbff 100%);"
  ></page-meta>
  <view class="message-page">
    <view class="hero-card">
      <view class="hero-top">
        <view>
          <text class="hero-title">消息</text>
        </view>
        <image
          class="hero-action-image"
          :src="addressBookIcon"
          mode="aspectFit"
          @click="goToContacts"
        ></image>
      </view>

      <view class="hero-stats">
        <view class="hero-stat">
          <text class="hero-stat-value">{{ totalUnread }}</text>
          <text class="hero-stat-label">未读消息</text>
        </view>
        <view class="hero-stat">
          <text class="hero-stat-value">{{ conversationList.length }}</text>
          <text class="hero-stat-label">最近会话</text>
        </view>
        <view class="hero-stat">
          <text class="hero-stat-value">{{ noticeTotal }}</text>
          <text class="hero-stat-label">互动提醒</text>
        </view>
      </view>
    </view>

    <view class="notice-card">
      <view class="section-header">
        <text class="section-title">通知中心</text>
        <text class="section-action" @click="clearUnread">清空通知未读</text>
      </view>

      <view class="notice-grid">
        <view class="notice-item" @click="goToNotice('mention')">
          <view class="notice-icon coral">
            <image class="notice-icon-image" :src="noticeIconMap.mention" mode="aspectFit"></image>
            <view v-if="noticeBadgeCount.mention" class="unread-badge">{{ formatBadgeCount(noticeBadgeCount.mention) }}</view>
          </view>
          <text class="notice-name">@我的</text>
        </view>
        <view class="notice-item" @click="goToNotice('like')">
          <view class="notice-icon yellow">
            <image class="notice-icon-image" :src="noticeIconMap.like" mode="aspectFit"></image>
            <view v-if="noticeBadgeCount.like" class="unread-badge">{{ formatBadgeCount(noticeBadgeCount.like) }}</view>
          </view>
          <text class="notice-name">收到的赞</text>
        </view>
        <view class="notice-item" @click="goToNotice('system')">
          <view class="notice-icon green">
            <image class="notice-icon-image" :src="noticeIconMap.system" mode="aspectFit"></image>
            <view v-if="noticeBadgeCount.system" class="unread-badge">{{ formatBadgeCount(noticeBadgeCount.system) }}</view>
          </view>
          <text class="notice-name">系统通知</text>
        </view>
      </view>
    </view>

    <view class="conversation-list">
      <view class="list-header">
        <text class="section-title">最近聊天</text>
        <view class="header-actions">
          <text class="section-action" @click="clearSessionUnread">一键已读</text>
          <text class="section-action" @click="toggleManageMode">{{ manageMode ? "取消" : "批量管理" }}</text>
        </view>
      </view>

      <view
        v-for="conversation in conversationList"
        :key="conversation.id"
        class="conversation-card"
        @click="goToChat(conversation)"
        @longpress="openConversationActions(conversation)"
      >
        <view v-if="manageMode" class="selector-wrap" @click.stop="toggleConversationSelection(conversation.id)">
          <view class="selector" :class="{ active: selectedConversationIds.includes(conversation.id) }">
            <u-icon
              v-if="selectedConversationIds.includes(conversation.id)"
              name="checkmark"
              size="12"
              color="#ffffff"
            ></u-icon>
          </view>
        </view>

        <view class="avatar-wrap">
          <image
            :src="conversation.targetUserAvatarUrl || conversation.targetUserAvatar || defaultAvatar(conversation.targetUserName)"
            mode="aspectFill"
            class="avatar"
          ></image>
          <view v-if="conversation.online" class="online-dot"></view>
        </view>

        <view class="conversation-main">
          <view class="conversation-top">
            <view class="name-row">
              <text class="conversation-name">{{ conversation.targetUserName || "校园好友" }}</text>
            </view>
            <text class="conversation-time">{{ formatTime(conversation.lastMessageTime) }}</text>
          </view>

          <view class="conversation-bottom">
            <text class="conversation-preview">{{ conversation.lastMessage || "开始新的对话吧" }}</text>
            <view v-if="conversation.unreadCount > 0" class="unread-pill">
              {{ conversation.unreadCount > 99 ? "99+" : conversation.unreadCount }}
            </view>
          </view>
        </view>
      </view>

      <view v-if="!conversationList.length" class="empty-state">
        <u-icon name="chat" size="80" color="#c8cede"></u-icon>
        <text class="empty-title">还没有聊天记录</text>
        <text class="empty-subtitle">先去联系人里和同学打个招呼吧</text>
      </view>

      <view v-if="manageMode && conversationList.length" class="manage-bar">
        <view class="manage-check-all" @click="toggleSelectAll">
          <view class="selector" :class="{ active: isAllSelected }">
            <u-icon v-if="isAllSelected" name="checkmark" size="12" color="#ffffff"></u-icon>
          </view>
          <text class="manage-check-all-text">全选</text>
        </view>
        <view class="manage-actions">
          <text class="manage-action" @click="batchReadSessions">标记已读</text>
          <text class="manage-action danger" @click="batchDeleteSessions">删除会话</text>
        </view>
      </view>

      <view class="safe-area"></view>
    </view>
  </view>
</template>

<script setup lang="ts">
import {computed, ref} from "vue";
import {onHide, onPullDownRefresh, onShow, onTabItemTap} from "@dcloudio/uni-app";
import type {ChatSessionItem, ChatSocketEvent} from "@/api/chat";
import {chatSessionListApi, deleteChatSessionApi, readChatSessionApi} from "@/api/chat";
import {noticeUnreadCountApi, readAllNoticeApi} from "@/api/notice";
import {connectChatSocket, subscribeChatSocket} from "@/utils/chatSocket";
import {ensureAuthorized} from "@/utils/auth";
import addressBookIcon from "@/static/message/address-book.png";
import noticeAtMe from "@/static/message/at-me.png";
import noticeReceivedLikes from "@/static/message/received-likes.png";
import noticeSystem from "@/static/message/system-notice.png";

const noticeIconMap = {
  mention: noticeAtMe,
  like: noticeReceivedLikes,
  system: noticeSystem,
};

const unreadCount = ref({
  mention: 0,
  like: 0,
  system: 0,
});

const conversationList = ref<ChatSessionItem[]>([]);
const manageMode = ref(false);
const selectedConversationIds = ref<string[]>([]);
let unsubscribeChatSocket: (() => void) | null = null;
let delayedRefreshTimer: ReturnType<typeof setTimeout> | null = null;
let refreshSerial = 0;

const noticeBadgeCount = computed(() => {
  return unreadCount.value;
});

const noticeTotal = computed(() => {
  return noticeBadgeCount.value.mention + noticeBadgeCount.value.like + noticeBadgeCount.value.system;
});

const sessionUnreadTotal = computed(() => {
  return conversationList.value.reduce((sum, item) => sum + item.unreadCount, 0);
});

const totalUnread = computed(() => {
  return noticeTotal.value + sessionUnreadTotal.value;
});

const isAllSelected = computed(() => {
  return !!conversationList.value.length && selectedConversationIds.value.length === conversationList.value.length;
});

const defaultAvatar = (name?: string) => {
  const text = encodeURIComponent((name || "U").slice(0, 1).toUpperCase());
  return `https://via.placeholder.com/96x96/4b6bfb/ffffff?text=${text}`;
};

const formatBadgeCount = (value: number) => {
  if (value > 99) return "99+";
  return String(value);
};

const formatTime = (timeStr?: string) => {
  if (!timeStr) return "";
  const date = new Date(timeStr.replace(/-/g, "/"));
  if (Number.isNaN(date.getTime())) return timeStr;
  const now = new Date();
  if (date.toDateString() === now.toDateString()) {
    return `${String(date.getHours()).padStart(2, "0")}:${String(date.getMinutes()).padStart(2, "0")}`;
  }
  if (date.getFullYear() === now.getFullYear()) {
    return `${date.getMonth() + 1}/${date.getDate()}`;
  }
  return `${date.getFullYear()}/${date.getMonth() + 1}/${date.getDate()}`;
};

const loadUnread = async () => {
  const res = await noticeUnreadCountApi();
  unreadCount.value = res.data.result;
};

const loadSessions = async () => {
  const res = await chatSessionListApi({ pageNum: 1, pageSize: 50 });
  conversationList.value = res.data.result.items || [];
};

const clearDelayedRefresh = () => {
  if (delayedRefreshTimer) {
    clearTimeout(delayedRefreshTimer);
    delayedRefreshTimer = null;
  }
};

const scheduleDelayedRefresh = (currentSerial: number) => {
  clearDelayedRefresh();
  delayedRefreshTimer = setTimeout(() => {
    if (currentSerial !== refreshSerial) {
      return;
    }
    void Promise.all([loadUnread(), loadSessions()]);
    delayedRefreshTimer = null;
  }, 450);
};

const refreshPageData = async () => {
  if (!ensureAuthorized()) return;
  refreshSerial += 1;
  const currentSerial = refreshSerial;
  clearDelayedRefresh();
  await connectChatSocket();
  if (!unsubscribeChatSocket) {
    unsubscribeChatSocket = subscribeChatSocket(handleChatSocketEvent);
  }
  await Promise.all([loadUnread(), loadSessions()]);
  scheduleDelayedRefresh(currentSerial);
};

const upsertSessionToTop = (session: ChatSessionItem) => {
  const list = conversationList.value.filter((item) => item.id !== session.id);
  conversationList.value = [session, ...list];
};

const handleChatSocketEvent = (event: ChatSocketEvent) => {
  if (event.type === "CHAT_ONLINE_STATUS" && event.userId !== undefined) {
    conversationList.value = conversationList.value.map((item) =>
      String(item.targetUserId) === String(event.userId) ? { ...item, online: !!event.online } : item,
    );
    return;
  }
  if (event.type !== "CHAT_SESSION_UPDATE" || !event.session) {
    return;
  }
  upsertSessionToTop(event.session);
};

const clearUnread = async () => {
  if (!noticeTotal.value) {
    uni.showToast({ title: "当前没有未读通知", icon: "none" });
    return;
  }
  await readAllNoticeApi();
  unreadCount.value = { mention: 0, like: 0, system: 0 };
  uni.showToast({ title: "通知未读已清空", icon: "success" });
};

const markConversationRead = async (conversation: ChatSessionItem) => {
  if (conversation.unreadCount <= 0) {
    uni.showToast({ title: "璇ヤ細璇濆凡缁忔槸宸茶", icon: "none" });
    return;
  }
  await readChatSessionApi(conversation.id);
  conversationList.value = conversationList.value.map((item) =>
    item.id === conversation.id ? { ...item, unreadCount: 0 } : item,
  );
  uni.showToast({ title: "会话已标记已读", icon: "success" });
};

const removeConversation = async (conversation: ChatSessionItem) => {
  await deleteChatSessionApi(conversation.id);
  conversationList.value = conversationList.value.filter((item) => item.id !== conversation.id);
  selectedConversationIds.value = selectedConversationIds.value.filter((id) => id !== conversation.id);
  uni.showToast({ title: "会话已删除", icon: "success" });
};

const openConversationActions = (conversation: ChatSessionItem) => {
  if (manageMode.value) return;
  const hasUnread = conversation.unreadCount > 0;
  const itemList = hasUnread ? ["标记为已读", "删除会话"] : ["删除会话"];
  uni.showActionSheet({
    itemList,
    success: async ({ tapIndex }) => {
      if (hasUnread && tapIndex === 0) {
        await markConversationRead(conversation);
        return;
      }
      const deleteIndex = hasUnread ? 1 : 0;
      if (tapIndex !== deleteIndex) return;
      uni.showModal({
        title: "鍒犻櫎浼氳瘽",
        content: "删除后当前会话记录将从消息列表移除，是否继续？",
        confirmColor: "#ff6f61",
        success: async (res) => {
          if (!res.confirm) return;
          await removeConversation(conversation);
        },
      });
    },
  });
};

const clearSessionUnread = async () => {
  const unreadSessions = conversationList.value.filter((item) => item.unreadCount > 0);
  if (!unreadSessions.length) {
    uni.showToast({ title: "褰撳墠娌℃湁鏈浼氳瘽", icon: "none" });
    return;
  }
  await Promise.all(unreadSessions.map((item) => readChatSessionApi(item.id)));
  conversationList.value = conversationList.value.map((item) => ({ ...item, unreadCount: 0 }));
  uni.showToast({ title: "会话未读已清空", icon: "success" });
};

const toggleManageMode = () => {
  manageMode.value = !manageMode.value;
  selectedConversationIds.value = [];
};

const toggleConversationSelection = (sessionId: string) => {
  if (selectedConversationIds.value.includes(sessionId)) {
    selectedConversationIds.value = selectedConversationIds.value.filter((id) => id !== sessionId);
    return;
  }
  selectedConversationIds.value = [...selectedConversationIds.value, sessionId];
};

const toggleSelectAll = () => {
  if (isAllSelected.value) {
    selectedConversationIds.value = [];
    return;
  }
  selectedConversationIds.value = conversationList.value.map((item) => item.id);
};

const batchReadSessions = async () => {
  if (!selectedConversationIds.value.length) {
    uni.showToast({ title: "请先选择会话", icon: "none" });
    return;
  }
  const unreadSessions = conversationList.value.filter(
    (item) => selectedConversationIds.value.includes(item.id) && item.unreadCount > 0,
  );
  if (unreadSessions.length) {
    await Promise.all(unreadSessions.map((item) => readChatSessionApi(item.id)));
  }
  conversationList.value = conversationList.value.map((item) =>
    selectedConversationIds.value.includes(item.id) ? { ...item, unreadCount: 0 } : item,
  );
  uni.showToast({ title: "已标记为已读", icon: "success" });
};

const batchDeleteSessions = async () => {
  if (!selectedConversationIds.value.length) {
    uni.showToast({ title: "请先选择会话", icon: "none" });
    return;
  }
  uni.showModal({
    title: "删除会话",
    content: `确认删除已选中的 ${selectedConversationIds.value.length} 个会话吗？`,
    confirmColor: "#ff6f61",
    success: async (res) => {
      if (!res.confirm) return;
      await Promise.all(selectedConversationIds.value.map((id) => deleteChatSessionApi(id)));
      conversationList.value = conversationList.value.filter((item) => !selectedConversationIds.value.includes(item.id));
      selectedConversationIds.value = [];
      manageMode.value = false;
      uni.showToast({ title: "会话已删除", icon: "success" });
    },
  });
};

const goToContacts = () => {
  uni.navigateTo({ url: "/pages/contacts/index" });
};

const goToNotice = (noticeType: string) => {
  uni.navigateTo({ url: `/pages/notice/list?type=${noticeType}` });
};

const goToChat = (conversation: ChatSessionItem) => {
  if (manageMode.value) {
    toggleConversationSelection(conversation.id);
    return;
  }
  uni.navigateTo({
    url: `/pages/chat/detail?sessionId=${conversation.id}&targetUserId=${conversation.targetUserId}&name=${encodeURIComponent(conversation.targetUserName || "")}&major=${encodeURIComponent(conversation.targetUserMajor || "")}`,
  });
};

const onRefresh = async () => {
  try {
    await refreshPageData();
    uni.showToast({ title: "消息已刷新", icon: "success" });
  } finally {
    uni.stopPullDownRefresh();
  }
};

onPullDownRefresh(onRefresh);

onShow(async () => {
  await refreshPageData();
});

onTabItemTap(() => {
  void refreshPageData();
});

onHide(() => {
  clearDelayedRefresh();
  if (unsubscribeChatSocket) {
    unsubscribeChatSocket();
    unsubscribeChatSocket = null;
  }
});
</script>

<style lang="scss" scoped>
.message-page {
  min-height: 100vh;
  padding: calc(var(--status-bar-height) + 20rpx) 24rpx 56rpx;
  background:
    radial-gradient(circle at top left, rgba(143, 211, 255, 0.34), transparent 28%),
    radial-gradient(circle at top right, rgba(255, 215, 146, 0.24), transparent 24%),
    linear-gradient(180deg, #f7f8ff 0%, #eef3ff 52%, #f8fbff 100%);
}

.hero-card {
  padding: 28rpx;
  border-radius: 36rpx;
  background: linear-gradient(135deg, #4b6bfb 0%, #6f8dff 45%, #8fd3ff 100%);
  color: #ffffff;
  box-shadow: 0 24rpx 50rpx rgba(75, 107, 251, 0.24);
}

.hero-top,
.hero-stats {
  display: flex;
  justify-content: space-between;
  align-items: center;
}

.hero-title {
  display: block;
  font-size: 40rpx;
  font-weight: 700;
}

.hero-action-image {
  width: 70rpx;
  height: 70rpx;
  display: block;
  margin-top: -2rpx;
  border-radius: 18rpx;
  box-shadow: 0 10rpx 18rpx rgba(39, 69, 158, 0.08);
}

.hero-stats {
  gap: 16rpx;
  margin-top: 24rpx;
}

.hero-stat {
  flex: 1;
  padding: 18rpx 16rpx;
  border-radius: 24rpx;
  background: rgba(255, 255, 255, 0.14);
}

.hero-stat-value,
.hero-stat-label {
  display: block;
}

.hero-stat-value {
  font-size: 32rpx;
  font-weight: 700;
}

.hero-stat-label {
  margin-top: 8rpx;
  font-size: 20rpx;
  color: rgba(255, 255, 255, 0.78);
}

.notice-card {
  @include section-shell;
  margin-top: 22rpx;
  padding: 26rpx;
}

.section-header,
.list-header {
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
  color: $campus-secondary;
}

.header-actions {
  display: flex;
  align-items: center;
  gap: 20rpx;
}

.notice-grid {
  display: grid;
  grid-template-columns: repeat(3, 1fr);
  gap: 14rpx;
  margin-top: 20rpx;
}

.notice-item {
  padding: 18rpx 10rpx 16rpx;
  text-align: center;
  border-radius: 24rpx;
  background: linear-gradient(180deg, #ffffff 0%, #fbfcff 100%);
  box-shadow:
    inset 0 0 0 1rpx rgba(233, 238, 255, 0.92),
    0 10rpx 20rpx rgba(48, 70, 136, 0.04);
}

.notice-icon {
  position: relative;
  width: 96rpx;
  height: 96rpx;
  margin: 0 auto 12rpx;
  border-radius: 28rpx;
  display: flex;
  align-items: center;
  justify-content: center;
  box-shadow:
    inset 0 0 0 1rpx rgba(255, 255, 255, 0.92),
    0 8rpx 18rpx rgba(90, 109, 166, 0.05);
}

.notice-icon-image {
  width: 64rpx;
  height: 64rpx;
  display: block;
}

.notice-icon.coral {
  background: linear-gradient(180deg, #ffffff 0%, #fff8f6 100%);
  border: 1rpx solid rgba(255, 140, 118, 0.16);
}

.notice-icon.yellow {
  background: linear-gradient(180deg, #ffffff 0%, #fffbf4 100%);
  border: 1rpx solid rgba(255, 188, 82, 0.16);
}

.notice-icon.green {
  background: linear-gradient(180deg, #ffffff 0%, #f6fcfa 100%);
  border: 1rpx solid rgba(98, 200, 166, 0.16);
}

.unread-badge {
  position: absolute;
  top: -4rpx;
  right: -6rpx;
  width: 30rpx;
  height: 30rpx;
  padding: 0;
  border-radius: 50%;
  background: linear-gradient(180deg, #f59aa0 0%, #ee7e88 100%);
  border: 2rpx solid #ffffff;
  color: #ffffff;
  font-size: 14rpx;
  font-weight: 700;
  display: flex;
  align-items: center;
  justify-content: center;
  box-sizing: border-box;
  line-height: 1;
  letter-spacing: -0.5rpx;
  box-shadow: 0 4rpx 10rpx rgba(238, 126, 136, 0.12);
}

.notice-name {
  display: block;
  font-size: 22rpx;
  font-weight: 700;
  line-height: 1.3;
  color: $uni-text-color;
}



.conversation-list {
  margin-top: 34rpx;
}

.conversation-card {
  display: flex;
  align-items: center;
  gap: 18rpx;
  padding: 22rpx;
  margin-top: 14rpx;
  margin-bottom: 16rpx;
  border-radius: 30rpx;
  @include section-shell;
}

.selector-wrap {
  display: flex;
  align-items: center;
  justify-content: center;
}

.selector {
  width: 34rpx;
  height: 34rpx;
  border-radius: 50%;
  border: 2rpx solid #c7cfde;
  background: #ffffff;
  display: flex;
  align-items: center;
  justify-content: center;
}

.selector.active {
  border-color: $campus-primary;
  background: $campus-primary;
}

.avatar-wrap {
  position: relative;
}

.avatar {
  width: 92rpx;
  height: 92rpx;
  border-radius: 50%;
}

.online-dot {
  position: absolute;
  right: 4rpx;
  bottom: 4rpx;
  width: 20rpx;
  height: 20rpx;
  border-radius: 50%;
  background: $campus-accent;
  border: 4rpx solid #ffffff;
}

.conversation-main {
  flex: 1;
  min-width: 0;
}

.conversation-top,
.conversation-bottom,
.name-row {
  display: flex;
  align-items: center;
  justify-content: space-between;
}

.name-row {
  justify-content: flex-start;
  gap: 10rpx;
}

.conversation-name {
  font-size: 28rpx;
  font-weight: 700;
  color: $uni-text-color;
}

.conversation-time {
  font-size: 20rpx;
  color: $uni-text-color-tertiary;
}

.conversation-preview {
  flex: 1;
  min-width: 0;
  margin-top: 12rpx;
  font-size: 22rpx;
  color: $uni-text-color-secondary;
  @include text-ellipsis(1);
}

.unread-pill {
  min-width: 38rpx;
  height: 38rpx;
  margin-left: 18rpx;
  border-radius: 999rpx;
  background: $campus-primary;
  color: #ffffff;
  font-size: 20rpx;
  display: flex;
  align-items: center;
  justify-content: center;
}

.empty-state {
  display: flex;
  flex-direction: column;
  align-items: center;
  padding: 120rpx 0;
}

.empty-title {
  margin-top: 20rpx;
  font-size: 28rpx;
  color: $uni-text-color-secondary;
}

.empty-subtitle {
  margin-top: 8rpx;
  font-size: 22rpx;
  color: $uni-text-color-tertiary;
}

.manage-bar {
  position: sticky;
  bottom: 24rpx;
  display: flex;
  align-items: center;
  justify-content: space-between;
  gap: 20rpx;
  padding: 22rpx 24rpx;
  margin-top: 20rpx;
  border-radius: 28rpx;
  background: rgba(255, 255, 255, 0.96);
  box-shadow: 0 18rpx 40rpx rgba(20, 35, 90, 0.12);
}

.manage-check-all {
  display: flex;
  align-items: center;
  gap: 12rpx;
}

.manage-check-all-text {
  font-size: 24rpx;
  color: $uni-text-color;
}

.manage-actions {
  display: flex;
  align-items: center;
  gap: 16rpx;
}

.manage-action {
  min-width: 132rpx;
  padding: 14rpx 20rpx;
  border-radius: 999rpx;
  text-align: center;
  font-size: 24rpx;
  color: $campus-primary;
  background: rgba(75, 107, 251, 0.1);
}

.manage-action.danger {
  color: #ff6f61;
  background: rgba(255, 111, 97, 0.12);
}

.safe-area {
  height: 48rpx;
}
</style>
