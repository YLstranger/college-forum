<template>
  <view class="chat-page">
    <view class="chat-header">
      <view>
        <text class="chat-name">{{ chatName }}</text>
        <text v-if="headerStatus" class="chat-status">{{ headerStatus }}</text>
      </view>
    </view>

    <scroll-view class="message-scroll" scroll-y="true" show-scrollbar="false" :scroll-top="scrollTop">
      <view
        v-for="item in messageList"
        :key="item.id"
        class="message-row"
        :class="{ self: item.self }"
        @longpress="openMessageActions(item)"
      >
        <image
          v-if="!item.self"
          :src="item.senderAvatarUrl || item.senderAvatar || defaultAvatar(item.senderName)"
          mode="aspectFill"
          class="message-avatar"
        ></image>

        <view class="message-bubble" :class="{ self: item.self, shared: item.messageType === 2 }">
          <text v-if="item.messageType === 9" class="message-revoked">{{ item.content }}</text>

          <template v-else-if="item.messageType === 2 && item.sharedPost">
            <text v-if="item.content && item.content !== sharedPostPreview(item.sharedPost.title)" class="message-share-note">
              {{ item.content }}
            </text>
            <view class="shared-post-card" @click="goToPost(item.sharedPost.postId)">
              <image
                v-if="item.sharedPost.coverUrl || item.sharedPost.coverImage"
                :src="item.sharedPost.coverUrl || item.sharedPost.coverImage"
                mode="aspectFill"
                class="shared-post-cover"
              ></image>
              <view class="shared-post-body">
                <text class="shared-post-badge">帖子分享</text>
                <text class="shared-post-title">{{ item.sharedPost.title }}</text>
                <text class="shared-post-summary">{{ item.sharedPost.summary || "点击查看帖子详情" }}</text>
                <view class="shared-post-meta">
                  <text>{{ item.sharedPost.forumName || "校园论坛" }}</text>
                  <text>·</text>
                  <text>{{ item.sharedPost.authorName || "匿名同学" }}</text>
                </view>
              </view>
            </view>
          </template>

          <text v-else class="message-text">{{ item.content }}</text>

          <view v-if="item.self && item.peerRead" class="message-meta self">
            <text class="message-read-status">对方已读</text>
          </view>
        </view>

        <image
          v-if="item.self"
          :src="item.senderAvatarUrl || item.senderAvatar || defaultAvatar(item.senderName)"
          mode="aspectFill"
          class="message-avatar"
        ></image>
      </view>

      <view v-if="!messageList.length" class="empty-state">
        <u-icon name="chat" size="72" color="#c8cede"></u-icon>
        <text class="empty-title">还没有消息</text>
        <text class="empty-subtitle">发个招呼，开始这段对话</text>
      </view>
    </scroll-view>

    <view class="composer-bar">
      <view class="composer-input">
        <u-icon name="edit-pen" size="14" color="#98a1bb"></u-icon>
        <input
          v-model.trim="draft"
          class="composer-field"
          maxlength="300"
          placeholder="输入消息..."
          confirm-type="send"
          @confirm="sendMessage"
          @input="handleDraftInput"
        />
      </view>
      <view class="composer-actions">
        <view class="composer-btn primary" @click="sendMessage">
          <text class="iconfont icon-send-fill composer-send-icon"></text>
        </view>
      </view>
    </view>
  </view>
</template>

<script setup lang="ts">
import {computed, nextTick, ref} from "vue";
import {onHide, onLoad, onShow} from "@dcloudio/uni-app";
import type {ChatMessageItem, ChatSocketEvent} from "@/api/chat";
import {chatMessageListApi, readChatSessionApi, revokeChatMessageApi, sendChatMessageApi} from "@/api/chat";
import {connectChatSocket, sendChatSocketPayload, subscribeChatSocket} from "@/utils/chatSocket";
import {ensureAuthorized} from "@/utils/auth";

const chatName = ref("校园聊天");
const sessionId = ref<string>();
const targetUserId = ref<string>();
const draft = ref("");
const messageList = ref<ChatMessageItem[]>([]);
const scrollTop = ref(0);
const peerOnline = ref(false);
const peerTyping = ref(false);
let unsubscribeChatSocket: (() => void) | null = null;
let typingResetTimer: ReturnType<typeof setTimeout> | null = null;
let typingThrottleTimer: ReturnType<typeof setTimeout> | null = null;

const headerStatus = computed(() => {
  if (peerTyping.value) {
    return "对方正在输入...";
  }
  if (peerOnline.value) {
    return "在线";
  }
  return "";
});

const defaultAvatar = (name?: string) => {
  const text = encodeURIComponent((name || "U").slice(0, 1).toUpperCase());
  return `https://via.placeholder.com/80x80/4b6bfb/ffffff?text=${text}`;
};

const sharedPostPreview = (title?: string) => `[帖子] ${title || "校园帖子"}`;

const updateScroll = async () => {
  await nextTick();
  scrollTop.value = messageList.value.length * 320;
};

const loadMessages = async () => {
  if (!sessionId.value) {
    messageList.value = [];
    return;
  }
  try {
    const res = await chatMessageListApi(sessionId.value, { pageNum: 1, pageSize: 100 });
    messageList.value = res.data.result.items || [];
    await updateScroll();
  } catch {
    sessionId.value = undefined;
    messageList.value = [];
  }
};

const resetTypingStateLater = () => {
  if (typingResetTimer) {
    clearTimeout(typingResetTimer);
  }
  typingResetTimer = setTimeout(() => {
    peerTyping.value = false;
    typingResetTimer = null;
  }, 1800);
};

const handleChatSocketEvent = async (event: ChatSocketEvent) => {
  if (event.type === "CHAT_ONLINE_STATUS" && String(event.userId) === String(targetUserId.value)) {
    peerOnline.value = !!event.online;
    if (!peerOnline.value) {
      peerTyping.value = false;
    }
    return;
  }

  if (!sessionId.value) {
    return;
  }

  if (event.type === "CHAT_MESSAGE" && event.message) {
    if (String(event.message.sessionId) !== String(sessionId.value)) {
      return;
    }
    if (messageList.value.some((item) => item.id === event.message?.id)) {
      return;
    }
    messageList.value = [...messageList.value, event.message];
    await updateScroll();
    try {
      await readChatSessionApi(sessionId.value);
    } catch (error) {
      console.warn("mark chat session read failed", error);
    }
    return;
  }

  if (event.type === "CHAT_READ" && String(event.sessionId) === String(sessionId.value)) {
    messageList.value = messageList.value.map((item) => (item.self ? { ...item, peerRead: true } : item));
    return;
  }

  if (event.type === "CHAT_REVOKE" && event.message) {
    messageList.value = messageList.value.map((item) =>
      item.id === event.message?.id ? { ...item, ...event.message, peerRead: false } : item,
    );
    return;
  }

  if (
    event.type === "CHAT_TYPING" &&
    String(event.sessionId) === String(sessionId.value) &&
    String(event.userId) === String(targetUserId.value)
  ) {
    peerTyping.value = !!event.typing;
    resetTypingStateLater();
  }
};

const openMessageActions = (message: ChatMessageItem) => {
  if (!message.self || message.messageType === 9) {
    return;
  }
  uni.showActionSheet({
    itemList: ["撤回消息"],
    success: async ({ tapIndex }) => {
      if (tapIndex !== 0) {
        return;
      }
      await revokeChatMessageApi(message.id);
      uni.showToast({ title: "消息已撤回", icon: "success" });
    },
  });
};

const handleDraftInput = () => {
  if (!targetUserId.value || typingThrottleTimer) {
    return;
  }
  sendChatSocketPayload({
    type: "CHAT_TYPING",
    targetUserId: targetUserId.value,
    sessionId: sessionId.value,
  });
  typingThrottleTimer = setTimeout(() => {
    typingThrottleTimer = null;
  }, 1200);
};

const sendMessage = async () => {
  if (!draft.value) return;
  if (!sessionId.value && !targetUserId.value) {
    uni.showToast({ title: "目标用户不存在", icon: "none" });
    return;
  }

  const content = draft.value;

  try {
    const res = await sendChatMessageApi({
      sessionId: sessionId.value,
      targetUserId: targetUserId.value,
      content,
    });
    sessionId.value = String(res.data.result.sessionId);
    draft.value = "";
    await loadMessages();
  } catch {
    if (!sessionId.value || !targetUserId.value) {
      return;
    }
    const retryRes = await sendChatMessageApi({
      targetUserId: targetUserId.value,
      content,
    });
    sessionId.value = String(retryRes.data.result.sessionId);
    draft.value = "";
    await loadMessages();
  }
};

const goToPost = (postId: string) => {
  uni.navigateTo({ url: `/pages/post/detail?id=${postId}` });
};

onLoad((options) => {
  if (typeof options?.name === "string" && options.name) {
    chatName.value = decodeURIComponent(options.name);
  }
  if (typeof options?.sessionId === "string" && options.sessionId) {
    sessionId.value = options.sessionId;
  }
  if (typeof options?.targetUserId === "string" && options.targetUserId) {
    targetUserId.value = options.targetUserId;
  }
});

onShow(async () => {
  if (!ensureAuthorized()) return;
  await connectChatSocket();
  if (!unsubscribeChatSocket) {
    unsubscribeChatSocket = subscribeChatSocket((event) => {
      void handleChatSocketEvent(event);
    });
  }
  await loadMessages();
});

onHide(() => {
  if (unsubscribeChatSocket) {
    unsubscribeChatSocket();
    unsubscribeChatSocket = null;
  }
  if (typingResetTimer) {
    clearTimeout(typingResetTimer);
    typingResetTimer = null;
  }
  if (typingThrottleTimer) {
    clearTimeout(typingThrottleTimer);
    typingThrottleTimer = null;
  }
  peerTyping.value = false;
});
</script>

<style lang="scss" scoped>
.chat-page {
  min-height: 100vh;
  padding: 24rpx 24rpx 148rpx;
}

.chat-header,
.composer-bar,
.composer-actions,
.shared-post-meta,
.message-meta {
  display: flex;
  align-items: center;
}

.chat-header,
.composer-bar,
.composer-actions {
  justify-content: space-between;
}

.chat-header {
  @include section-shell;
  padding: 22rpx 24rpx;
  margin-bottom: 18rpx;
}

.chat-name,
.chat-status,
.empty-title,
.empty-subtitle,
.message-text,
.message-revoked,
.message-read-status,
.message-share-note,
.shared-post-badge,
.shared-post-title,
.shared-post-summary {
  display: block;
}

.chat-name {
  font-size: 30rpx;
  font-weight: 700;
  color: $uni-text-color;
}

.chat-status {
  margin-top: 8rpx;
  font-size: 20rpx;
  color: $uni-text-color-tertiary;
}

.message-scroll {
  height: calc(100vh - 280rpx);
}

.empty-state {
  display: flex;
  flex-direction: column;
  align-items: center;
  padding: 140rpx 0;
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

.message-row {
  display: flex;
  align-items: flex-end;
  gap: 12rpx;
  margin-bottom: 18rpx;
}

.message-row.self {
  justify-content: flex-end;
}

.message-avatar {
  width: 72rpx;
  height: 72rpx;
  border-radius: 50%;
  flex-shrink: 0;
}

.message-bubble {
  max-width: 520rpx;
  padding: 18rpx;
  border-radius: 24rpx 24rpx 24rpx 8rpx;
  background: rgba(255, 255, 255, 0.9);
  box-shadow: $uni-shadow-sm;
}

.message-bubble.self {
  border-radius: 24rpx 24rpx 8rpx 24rpx;
  background: linear-gradient(135deg, #ff6f61 0%, #ff9c7f 100%);
}

.message-bubble.shared {
  padding-bottom: 16rpx;
}

.message-text,
.message-share-note {
  font-size: 24rpx;
  line-height: 1.7;
  color: $uni-text-color;
}

.message-revoked {
  font-size: 22rpx;
  line-height: 1.7;
  color: $uni-text-color-tertiary;
  font-style: italic;
}

.message-share-note {
  margin-bottom: 12rpx;
}

.message-bubble.self .message-text,
.message-bubble.self .message-read-status,
.message-bubble.self .message-share-note {
  color: #ffffff;
}

.message-meta {
  gap: 10rpx;
  margin-top: 10rpx;
}

.message-meta.self {
  justify-content: flex-end;
}

.message-read-status {
  font-size: 18rpx;
  color: $campus-accent;
}

.shared-post-card {
  width: 100%;
  overflow: hidden;
  border-radius: 22rpx;
  background: rgba(246, 248, 255, 0.95);
}

.message-bubble.self .shared-post-card {
  background: rgba(255, 255, 255, 0.18);
}

.shared-post-cover {
  width: 100%;
  height: 220rpx;
}

.shared-post-body {
  padding: 18rpx;
}

.shared-post-badge {
  font-size: 18rpx;
  color: #6b76ff;
}

.message-bubble.self .shared-post-badge {
  color: rgba(255, 255, 255, 0.9);
}

.shared-post-title {
  margin-top: 8rpx;
  font-size: 26rpx;
  font-weight: 700;
  line-height: 1.45;
  color: $uni-text-color;
}

.message-bubble.self .shared-post-title,
.message-bubble.self .shared-post-summary,
.message-bubble.self .shared-post-meta {
  color: #ffffff;
}

.shared-post-summary {
  margin-top: 10rpx;
  font-size: 21rpx;
  line-height: 1.6;
  color: $uni-text-color-secondary;
}

.shared-post-meta {
  gap: 8rpx;
  margin-top: 12rpx;
  font-size: 18rpx;
  color: $uni-text-color-tertiary;
}

.composer-bar {
  position: fixed;
  left: 24rpx;
  right: 24rpx;
  bottom: 24rpx;
  gap: 12rpx;
  padding: 10rpx 12rpx;
  border-radius: 24rpx;
  background: rgba(255, 255, 255, 0.88);
  box-shadow: 0 14rpx 28rpx rgba(32, 52, 110, 0.1);
  backdrop-filter: blur(16px);
}

.composer-input {
  flex: 1;
  height: 68rpx;
  display: flex;
  align-items: center;
  gap: 8rpx;
  padding: 0 16rpx;
  border-radius: 999rpx;
  background: rgba(240, 243, 251, 0.92);
}

.composer-field {
  flex: 1;
  min-width: 0;
  font-size: 21rpx;
  color: $uni-text-color;
}

.composer-actions {
  gap: 8rpx;
}

.composer-btn {
  width: 68rpx;
  height: 68rpx;
  border-radius: 20rpx;
  background: $uni-bg-color-grey;
  display: flex;
  align-items: center;
  justify-content: center;
}

.composer-btn.primary {
  background: linear-gradient(135deg, #4b6bfb 0%, #76b8ff 100%);
  box-shadow: 0 10rpx 22rpx rgba(75, 107, 251, 0.22);
}

.composer-send-icon {
  font-size: 30rpx;
  color: #ffffff;
  line-height: 1;
}
</style>
