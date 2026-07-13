package cn.lenmotion.donut.system.entity.vo.app;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

@Data
@Schema(description = "App post share response")
public class AppPostShareVO {

    @Schema(description = "Created chat message id")
    private Long messageId;

    @Schema(description = "Chat session id")
    private Long sessionId;

    @Schema(description = "Target user id")
    private Long targetUserId;
}
