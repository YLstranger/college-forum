package cn.lenmotion.donut.system.websocket;

import cn.dev33.satoken.stp.StpUtil;
import cn.hutool.core.util.ObjUtil;
import cn.hutool.extra.spring.SpringUtil;
import cn.lenmotion.donut.core.constants.BaseConstants;
import cn.lenmotion.donut.core.context.TenantContext;
import cn.lenmotion.donut.core.entity.LoginInfo;
import cn.lenmotion.donut.core.entity.ResponseResult;
import cn.lenmotion.donut.core.enums.ResponseCodeEnum;
import cn.lenmotion.donut.system.entity.vo.app.AppChatSocketEventVO;
import com.alibaba.fastjson.JSONObject;
import com.alibaba.fastjson.serializer.SerializerFeature;
import jakarta.websocket.OnClose;
import jakarta.websocket.OnMessage;
import jakarta.websocket.OnOpen;
import jakarta.websocket.Session;
import jakarta.websocket.server.PathParam;
import jakarta.websocket.server.ServerEndpoint;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;
import org.springframework.stereotype.Service;

import java.io.IOException;
import java.net.URLDecoder;
import java.nio.charset.StandardCharsets;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

@Slf4j
@Service
@Component
@ServerEndpoint(value = "/ws/chat/{token}")
public class ChatWebsocketEndpoint {

    private static final String HEARTBEAT = "heartbeat";

    private static final ConcurrentHashMap<String, ConcurrentHashMap<String, WebsocketBean>> WEB_SOCKET_MAP = new ConcurrentHashMap<>();
    private static final ConcurrentHashMap<String, String> TOKEN_USER_MAP = new ConcurrentHashMap<>();

    @OnOpen
    public void onOpen(Session session, @PathParam("token") String tokenParam) throws IOException {
        String token = normalizeToken(tokenParam);
        Long loginId = resolveLoginId(token);
        if (loginId == null) {
            session.getBasicRemote().sendText(JSONObject.toJSONString(ResponseResult.unLogin()));
            session.close();
            return;
        }
        Long tenantId = resolveTenantId(loginId);
        if (tenantId == null) {
            session.getBasicRemote().sendText(JSONObject.toJSONString(ResponseResult.unLogin()));
            session.close();
            return;
        }

        try {
            TenantContext.setTenant(tenantId);
            session.getAsyncRemote().setSendTimeout(5000);

            WebsocketBean websocketBean = new WebsocketBean();
            websocketBean.setSession(session);
            websocketBean.setUserId(loginId.toString());
            websocketBean.setToken(token);

            ConcurrentHashMap<String, WebsocketBean> websocketBeanMap = WEB_SOCKET_MAP.getOrDefault(
                    loginId.toString(),
                    new ConcurrentHashMap<>()
            );
            websocketBeanMap.put(token, websocketBean);
            WEB_SOCKET_MAP.put(loginId.toString(), websocketBeanMap);
            TOKEN_USER_MAP.put(token, loginId.toString());

            AppChatSocketEventVO event = new AppChatSocketEventVO();
            event.setType(AppChatSocketEventVO.TYPE_CONNECTED);
            this.sendMessage(ResponseResult.success(event), session);

            log.info("chat websocket connected, userId={}, tenantId={}", loginId, tenantId);
            SpringUtil.getBean(ChatRealtimeService.class).publishOnlineStatus(tenantId, loginId, true);
        } finally {
            TenantContext.clear();
        }
    }

    @OnClose
    public void onClose(@PathParam("token") String tokenParam, Session session) {
        String token = normalizeToken(tokenParam);
        Long loginId = resolveLoginId(token);
        Long tenantId = resolveTenantId(loginId);
        if (loginId != null && WEB_SOCKET_MAP.containsKey(loginId.toString())) {
            ConcurrentHashMap<String, WebsocketBean> websocketBeanMap = WEB_SOCKET_MAP.get(loginId.toString());
            if (token != null) {
                websocketBeanMap.remove(token);
            }
            if (websocketBeanMap.isEmpty()) {
                WEB_SOCKET_MAP.remove(loginId.toString());
                if (tenantId != null) {
                    try {
                        TenantContext.setTenant(tenantId);
                        SpringUtil.getBean(ChatRealtimeService.class).publishOnlineStatus(tenantId, loginId, false);
                    } finally {
                        TenantContext.clear();
                    }
                }
            } else {
                WEB_SOCKET_MAP.put(loginId.toString(), websocketBeanMap);
            }
        }
        if (token != null) {
            TOKEN_USER_MAP.remove(token);
        }
        try {
            session.close();
        } catch (IOException e) {
            log.error("close chat websocket failed", e);
        }
    }

    @OnMessage
    public void onMessage(String message, @PathParam("token") String tokenParam, Session session) {
        String token = normalizeToken(tokenParam);
        Long loginId = resolveLoginId(token);
        if (loginId != null && HEARTBEAT.equals(message)) {
            this.sendMessage(ResponseResult.custom(ResponseCodeEnum.HEARTBEAT), session);
            return;
        }

        Long tenantId = resolveTenantId(loginId);
        if (loginId != null && tenantId != null) {
            try {
                TenantContext.setTenant(tenantId);
                ChatClientCommand command = JSONObject.parseObject(message, ChatClientCommand.class);
                if (command != null && ObjUtil.equal(command.getType(), AppChatSocketEventVO.TYPE_TYPING)) {
                    SpringUtil.getBean(ChatRealtimeService.class)
                            .publishTyping(tenantId, loginId, command.getTargetUserId(), command.getSessionId());
                    return;
                }
            } catch (Exception e) {
                log.warn("parse chat websocket command failed, message={}", message, e);
            } finally {
                TenantContext.clear();
            }
        }

        log.info("received chat websocket message, userId={}, message={}", loginId, message);
    }

    public void sendMessage(AppChatSocketEventVO event, Long userId) {
        if (userId == null || !WEB_SOCKET_MAP.containsKey(userId.toString())) {
            return;
        }
        String userIdText = userId.toString();
        ConcurrentHashMap<String, WebsocketBean> websocketBeanMap = WEB_SOCKET_MAP.get(userIdText);
        if (websocketBeanMap == null || websocketBeanMap.isEmpty()) {
            WEB_SOCKET_MAP.remove(userIdText);
            return;
        }
        for (Map.Entry<String, WebsocketBean> entry : websocketBeanMap.entrySet()) {
            WebsocketBean websocketBean = entry.getValue();
            Session targetSession = websocketBean.getSession();
            if (targetSession == null || !targetSession.isOpen()) {
                websocketBeanMap.remove(entry.getKey());
                TOKEN_USER_MAP.remove(entry.getKey());
                continue;
            }
            this.sendMessage(ResponseResult.success(event), targetSession, () -> {
                websocketBeanMap.remove(entry.getKey());
                TOKEN_USER_MAP.remove(entry.getKey());
            });
        }
        if (websocketBeanMap.isEmpty()) {
            WEB_SOCKET_MAP.remove(userIdText);
        }
    }

    public void closeByUser(String userId, String token) {
        String normalizedToken = normalizeToken(token);
        if (normalizedToken == null) {
            return;
        }
        ConcurrentHashMap<String, WebsocketBean> websocketBeanMap = WEB_SOCKET_MAP.get(userId);
        if (websocketBeanMap == null || websocketBeanMap.isEmpty()) {
            return;
        }
        WebsocketBean websocketBean = websocketBeanMap.get(normalizedToken);
        if (ObjUtil.isNull(websocketBean)) {
            return;
        }
        try {
            websocketBean.getSession().close();
        } catch (IOException e) {
            log.error("close chat websocket failed", e);
        }
    }

    private <T> void sendMessage(ResponseResult<T> result, Session session) {
        this.sendMessage(result, session, null);
    }

    private <T> void sendMessage(ResponseResult<T> result, Session session, Runnable onFailure) {
        if (session == null || !session.isOpen()) {
            if (onFailure != null) {
                onFailure.run();
            }
            return;
        }
        try {
            String payload = JSONObject.toJSONString(result, SerializerFeature.BrowserCompatible);
            session.getAsyncRemote().sendText(payload, sendResult -> {
                if (sendResult.isOK()) {
                    return;
                }
                if (onFailure != null) {
                    onFailure.run();
                }
                Throwable exception = sendResult.getException();
                if (exception == null) {
                    log.error("send chat websocket message failed");
                    return;
                }
                log.error("send chat websocket message failed", exception);
            });
        } catch (Exception e) {
            if (onFailure != null) {
                onFailure.run();
            }
            log.error("send chat websocket message failed", e);
        }
    }

    private String normalizeToken(String tokenParam) {
        if (tokenParam == null) {
            return null;
        }
        String token;
        try {
            token = URLDecoder.decode(tokenParam, StandardCharsets.UTF_8);
        } catch (IllegalArgumentException e) {
            token = tokenParam;
        }
        if (token.regionMatches(true, 0, "Bearer ", 0, 7)) {
            return token.substring(7).trim();
        }
        return token.trim();
    }

    private Long resolveLoginId(String token) {
        if (token == null || token.isBlank()) {
            return null;
        }
        Object loginId = StpUtil.getLoginIdByToken(token);
        if (loginId != null) {
            return Long.valueOf(loginId.toString());
        }
        String cachedUserId = TOKEN_USER_MAP.get(token);
        if (cachedUserId == null) {
            return null;
        }
        return Long.valueOf(cachedUserId);
    }

    private Long resolveTenantId(Long loginId) {
        if (loginId == null) {
            return null;
        }
        Object sessionValue = StpUtil.getSessionByLoginId(loginId).get(BaseConstants.SESSION_LOGIN_INFO);
        if (!(sessionValue instanceof LoginInfo loginInfo)) {
            return null;
        }
        return loginInfo.getTenantId();
    }
}
