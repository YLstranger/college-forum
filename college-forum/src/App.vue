<script setup lang="ts">
import {onHide, onLaunch, onShow} from "@dcloudio/uni-app";
import {currentUserApi} from "@/api/user";
import {connectChatSocket} from "@/utils/chatSocket";
import {hasLogin, HOME_TAB, installRouteGuards, isPublicRoute, LOGIN_PAGE, redirectToLogin} from "@/utils/auth";

let checkingSession = false;

const verifySession = async () => {
  if (!hasLogin() || checkingSession) {
    return false;
  }

  checkingSession = true;
  try {
    await currentUserApi();
    return true;
  } catch (error) {
    console.warn("session verify failed", error);
    return false;
  } finally {
    checkingSession = false;
  }
};

const ensureSocketReady = async () => {
  if (!hasLogin()) {
    return false;
  }
  return await connectChatSocket();
};

const guardRoute = async () => {
  const pages = getCurrentPages();
  const currentRoute = pages[pages.length - 1]?.route;

  if (!currentRoute) {
    if (!hasLogin()) {
      uni.reLaunch({ url: LOGIN_PAGE });
      return;
    }
    const sessionOk = await verifySession();
    if (!sessionOk) {
      return;
    }
    void ensureSocketReady();
    return;
  }

  if (!hasLogin() && !isPublicRoute(currentRoute)) {
    redirectToLogin("请先登录");
    return;
  }

  if (hasLogin() && currentRoute === "pages/login/index") {
    uni.switchTab({ url: HOME_TAB });
    return;
  }

  if (hasLogin() && !isPublicRoute(currentRoute)) {
    const sessionOk = await verifySession();
    if (!sessionOk) {
      return;
    }
    void ensureSocketReady();
  }
};

onLaunch(() => {
  installRouteGuards();
  void guardRoute();
});

onShow(() => {
  void guardRoute();
});

onHide(() => {
  console.log("App Hide");
});
</script>

<style lang="scss">
@import "@/static/iconfont/iconfont.css";

page {
  background: $uni-bg-color-page;
  color: $uni-text-color;
  font-family: "PingFang SC", "Microsoft YaHei", sans-serif;
}

view,
text,
button,
input,
textarea {
  box-sizing: border-box;
}

image {
  display: block;
}

.safe-area {
  padding-bottom: constant(safe-area-inset-bottom);
  padding-bottom: env(safe-area-inset-bottom);
}
</style>
