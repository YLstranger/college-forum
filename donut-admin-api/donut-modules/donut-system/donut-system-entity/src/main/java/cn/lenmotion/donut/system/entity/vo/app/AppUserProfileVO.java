package cn.lenmotion.donut.system.entity.vo.app;

import cn.lenmotion.donut.core.constants.BaseConstants;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;
import org.dromara.core.trans.anno.Trans;
import org.dromara.core.trans.constant.TransType;

@Data
@Schema(description = "App 他人主页资料")
public class AppUserProfileVO {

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

    @Schema(description = "学院")
    private String college;

    @Schema(description = "年级")
    private String grade;

    @Schema(description = "专业")
    private String major;

    @Schema(description = "是否已关注")
    private Boolean followed;

    @Schema(description = "粉丝数")
    private Integer fans;

    @Schema(description = "关注数")
    private Integer following;

    @Schema(description = "已发布帖子数")
    private Integer postCount;
}
