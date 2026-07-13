package cn.lenmotion.donut.system.entity.request;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.Size;
import lombok.Data;

@Data
@Schema(description = "App更新个人简介请求")
public class AppUserBioUpdateRequest {

    @Schema(description = "个人简介")
    @Size(max = 100, message = "个人简介长度不能超过100个字符")
    private String bio;
}
