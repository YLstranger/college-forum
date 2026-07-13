package cn.lenmotion.donut.system.entity.vo.app;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

@Data
@Schema(description = "App聊天实时事件")
public class AppChatSocketEventVO {

    public static final String TYPE_MESSAGE = "CHAT_MESSAGE";
    public static final String TYPE_SESSION_UPDATE = "CHAT_SESSION_UPDATE";
    public static final String TYPE_READ = "CHAT_READ";
    public static final String TYPE_TYPING = "CHAT_TYPING";
    public static final String TYPE_ONLINE_STATUS = "CHAT_ONLINE_STATUS";
    public static final String TYPE_REVOKE = "CHAT_REVOKE";
    public static final String TYPE_CONNECTED = "CHAT_CONNECTED";

    private String type;

    private AppChatMessageVO message;

    private AppChatSessionVO session;

    private Long sessionId;

    private Long readerId;

    private Long userId;

    private Boolean online;

    private Boolean typing;
}
