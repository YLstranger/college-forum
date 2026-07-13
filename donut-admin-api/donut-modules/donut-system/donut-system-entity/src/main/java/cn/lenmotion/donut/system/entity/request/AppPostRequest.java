package cn.lenmotion.donut.system.entity.request;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.Data;

@Data
@Schema(description = "App发帖请求")
public class AppPostRequest {

    @NotNull(message = "板块不能为空")
    @Schema(description = "板块ID")
    private Long forumId;

    @NotBlank(message = "标题不能为空")
    @Schema(description = "标题")
    private String title;

    @NotBlank(message = "正文不能为空")
    @Schema(description = "正文")
    private String content;

    @Schema(description = "正文HTML")
    private String contentHtml;

    @Schema(description = "封面图")
    private String coverImage;
}
