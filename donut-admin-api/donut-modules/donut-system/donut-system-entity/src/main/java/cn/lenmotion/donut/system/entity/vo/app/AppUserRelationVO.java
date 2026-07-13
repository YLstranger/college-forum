package cn.lenmotion.donut.system.entity.vo.app;

import cn.lenmotion.donut.core.constants.BaseConstants;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;
import org.dromara.core.trans.anno.Trans;
import org.dromara.core.trans.constant.TransType;

import java.time.LocalDateTime;

@Data
@Schema(description = "App用户关系项")
public class AppUserRelationVO {

    @Schema(description = "用户ID")
    private Long id;

    @Schema(description = "用户名")
    private String username;

    @Schema(description = "昵称")
    private String nickName;

    @Schema(description = "头像")
    @Trans(type = TransType.AUTO_TRANS, key = BaseConstants.STORAGE_NAMESPACE, ref = "avatarUrl")
    private String avatar;

    @Schema(description = "头像访问地址")
    private String avatarUrl;

    @Schema(description = "个人简介")
    private String bio;

    @Schema(description = "专业/标识")
    private String major;

    @Schema(description = "是否已关注")
    private Boolean followed;

    @Schema(description = "关系创建时间")
    private LocalDateTime createTime;
}
