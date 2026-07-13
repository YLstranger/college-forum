package cn.lenmotion.donut.system.entity.request;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import lombok.Data;

@Data
@Schema(description = "App个人信息修改请求")
public class AppUserProfileUpdateRequest {

    @Schema(description = "用户昵称")
    @NotBlank(message = "用户昵称不能为空")
    @Size(max = 30, message = "用户昵称长度不能超过30个字符")
    private String nickName;

    @Schema(description = "用户性别")
    @NotBlank(message = "用户性别不能为空")
    @Size(max = 10, message = "用户性别长度不能超过10个字符")
    private String sex;
}
