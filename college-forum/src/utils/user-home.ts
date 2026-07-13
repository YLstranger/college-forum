export interface UserHomeQueryPayload {
  userId?: string;
}

export const navigateToUserHome = (payload: UserHomeQueryPayload) => {
  if (!payload.userId) return;
  uni.navigateTo({ url: `/pages/profile/user-home?userId=${encodeURIComponent(payload.userId)}` });
};
