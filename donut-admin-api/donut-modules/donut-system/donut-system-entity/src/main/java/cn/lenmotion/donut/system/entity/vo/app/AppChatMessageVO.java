package cn.lenmotion.donut.system.entity.vo.app;

import cn.lenmotion.donut.core.constants.BaseConstants;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;
import org.dromara.core.trans.anno.Trans;
import org.dromara.core.trans.constant.TransType;

import java.time.LocalDateTime;

@Data
@Schema(description = "App聊天消息")
public class AppChatMessageVO {

    private Long id;

    private Long sessionId;

    private Long senderId;

    private Long receiverId;

    private String senderName;

    @Trans(type = TransType.AUTO_TRANS, key = BaseConstants.STORAGE_NAMESPACE, ref = "senderAvatarUrl")
    private String senderAvatar;

    private String senderAvatarUrl;

    private String content;

    private Integer messageType;

    private Integer bizType;

    private Long bizId;

    private AppChatSharedPostVO sharedPost;

    private Boolean isRead;

    private Boolean self;

    private LocalDateTime createTime;
}
