package cn.lenmotion.donut.system.websocket;

import cn.lenmotion.donut.system.entity.vo.app.AppChatSocketEventVO;
import lombok.Data;

@Data
public class ChatSocketPayload {

    private Long userId;

    private AppChatSocketEventVO event;
}
