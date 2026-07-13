package cn.lenmotion.donut.system.entity.request;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import lombok.Data;

@Data
@Schema(description = "App post share request")
public class AppPostShareRequest {

    @NotNull(message = "Target user is required")
    @Schema(description = "Target user id")
    private Long targetUserId;

    @Size(max = 200, message = "Share note cannot exceed 200 characters")
    @Schema(description = "Optional share note")
    private String shareNote;
}
