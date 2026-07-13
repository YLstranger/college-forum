package cn.lenmotion.donut.system.websocket;

import cn.hutool.core.util.StrUtil;
import cn.lenmotion.donut.system.entity.po.BbsChatSession;
import cn.lenmotion.donut.system.entity.vo.app.AppChatSocketEventVO;
import cn.lenmotion.donut.system.mapper.BbsChatSessionMapper;
import com.baomidou.mybatisplus.core.toolkit.Wrappers;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
@RequiredArgsConstructor
public class ChatRealtimeService {

    private final BbsChatSessionMapper bbsChatSessionMapper;
    private final ChatPublisher chatPublisher;

    public void publishOnlineStatus(Long tenantId, Long userId, boolean online) {
        if (tenantId == null || userId == null) {
            return;
        }
        List<Long> peerUserIds = bbsChatSessionMapper.selectPeerUserIds(tenantId, userId);
        for (Long peerUserId : peerUserIds) {
            AppChatSocketEventVO event = new AppChatSocketEventVO();
            event.setType(AppChatSocketEventVO.TYPE_ONLINE_STATUS);
            event.setUserId(userId);
            event.setOnline(online);
            publish(peerUserId, event);
        }
    }

    public void publishTyping(Long tenantId, Long senderId, String targetUserIdText, String senderSessionIdText) {
        Long targetUserId = parseId(targetUserIdText);
        Long senderSessionId = parseId(senderSessionIdText);
        if (tenantId == null || senderId == null || targetUserId == null) {
            return;
        }
        BbsChatSession targetSession = bbsChatSessionMapper.selectOne(Wrappers.<BbsChatSession>lambdaQuery()
                .eq(BbsChatSession::getTenantId, tenantId)
                .eq(BbsChatSession::getUserId, targetUserId)
                .eq(BbsChatSession::getTargetUserId, senderId)
                .last(" limit 1 "));
        AppChatSocketEventVO event = new AppChatSocketEventVO();
        event.setType(AppChatSocketEventVO.TYPE_TYPING);
        event.setUserId(senderId);
        event.setTyping(Boolean.TRUE);
        event.setSessionId(targetSession != null ? targetSession.getId() : senderSessionId);
        publish(targetUserId, event);
    }

    private void publish(Long userId, AppChatSocketEventVO event) {
        ChatSocketPayload payload = new ChatSocketPayload();
        payload.setUserId(userId);
        payload.setEvent(event);
        chatPublisher.publish(payload);
    }

    private Long parseId(String idText) {
        if (StrUtil.isBlank(idText)) {
            return null;
        }
        try {
            return Long.valueOf(idText);
        } catch (NumberFormatException exception) {
            return null;
        }
    }
}
