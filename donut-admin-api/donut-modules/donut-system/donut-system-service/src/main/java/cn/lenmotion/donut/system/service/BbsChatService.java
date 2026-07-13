package cn.lenmotion.donut.system.service;

import cn.lenmotion.donut.core.entity.PageResult;
import cn.lenmotion.donut.core.service.DonutService;
import cn.lenmotion.donut.system.entity.po.BbsChatSession;
import cn.lenmotion.donut.system.entity.query.AppChatMessageQuery;
import cn.lenmotion.donut.system.entity.query.AppChatSessionQuery;
import cn.lenmotion.donut.system.entity.request.AppChatMessageRequest;
import cn.lenmotion.donut.system.entity.vo.app.AppChatMessageVO;
import cn.lenmotion.donut.system.entity.vo.app.AppChatSessionVO;

public interface BbsChatService extends DonutService<BbsChatSession> {

    PageResult<AppChatSessionVO> getSessionPage(Long userId, AppChatSessionQuery query);

    PageResult<AppChatMessageVO> getMessagePage(Long userId, Long sessionId, AppChatMessageQuery query);

    Boolean readSession(Long userId, Long sessionId);

    Boolean deleteSession(Long userId, Long sessionId);

    AppChatMessageVO sendMessage(Long userId, AppChatMessageRequest request);

    AppChatMessageVO sendSharedPostMessage(Long userId, Long targetUserId, Long postId, String shareNote);

    Boolean revokeMessage(Long userId, Long messageId);
}
