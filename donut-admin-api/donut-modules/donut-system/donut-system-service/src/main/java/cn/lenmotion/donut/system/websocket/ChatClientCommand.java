package cn.lenmotion.donut.system.websocket;

import lombok.Data;

@Data
public class ChatClientCommand {

    private String type;

    private String targetUserId;

    private String sessionId;
}
