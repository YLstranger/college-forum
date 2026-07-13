package cn.lenmotion.donut.system.entity.request;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotBlank;
import lombok.Data;

@Data
@Schema(description = "App发送聊天消息")
public class AppChatMessageRequest {

    @Schema(description = "会话ID")
    private Long sessionId;

    @Schema(description = "目标用户ID")
    private Long targetUserId;

    @NotBlank(message = "消息内容不能为空")
    @Schema(description = "消息内容")
    private String content;

    @Schema(description = "消息类型")
    private Integer messageType = 1;
}
