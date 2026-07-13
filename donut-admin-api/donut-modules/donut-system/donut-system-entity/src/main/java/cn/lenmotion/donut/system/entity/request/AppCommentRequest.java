package cn.lenmotion.donut.system.entity.request;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import lombok.Data;

@Data
@Schema(description = "App评论请求")
public class AppCommentRequest {

    @NotNull(message = "帖子ID不能为空")
    private Long postId;

    @Schema(description = "父评论ID")
    private Long parentId;

    @Schema(description = "回复目标评论ID")
    private Long replyCommentId;

    @Schema(description = "被回复用户ID")
    private Long replyUserId;

    @NotBlank(message = "评论内容不能为空")
    @Size(max = 1000, message = "评论内容不能超过1000个字符")
    private String content;
}
