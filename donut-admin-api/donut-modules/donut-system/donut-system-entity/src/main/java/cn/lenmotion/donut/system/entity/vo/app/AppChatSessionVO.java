package cn.lenmotion.donut.system.entity.vo.app;

import cn.lenmotion.donut.core.constants.BaseConstants;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;
import org.dromara.core.trans.anno.Trans;
import org.dromara.core.trans.constant.TransType;

import java.time.LocalDateTime;

@Data
@Schema(description = "App聊天会话")
public class AppChatSessionVO {

    private Long id;

    private Long targetUserId;

    private String targetUserName;

    @Trans(type = TransType.AUTO_TRANS, key = BaseConstants.STORAGE_NAMESPACE, ref = "targetUserAvatarUrl")
    private String targetUserAvatar;

    private String targetUserAvatarUrl;

    private String targetUserBio;

    private String targetUserMajor;

    private String lastMessage;

    private LocalDateTime lastMessageTime;

    private Integer unreadCount;
}
