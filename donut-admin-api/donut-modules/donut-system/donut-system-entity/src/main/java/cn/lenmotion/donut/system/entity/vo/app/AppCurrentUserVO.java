package cn.lenmotion.donut.system.entity.vo.app;

import cn.lenmotion.donut.core.constants.BaseConstants;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;
import org.dromara.core.trans.anno.Trans;
import org.dromara.core.trans.constant.TransType;

@Data
@Schema(description = "App当前用户")
public class AppCurrentUserVO {

    @Schema(description = "用户ID")
    private Long id;

    @Schema(description = "用户名")
    private String username;

    @Schema(description = "昵称")
    private String nickName;

    @Schema(description = "真实姓名")
    private String realName;

    @Schema(description = "性别")
    private String sex;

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

    @Schema(description = "专业/标识")
    private String major;

    @Schema(description = "背景图")
    private String backgroundUrl;

    @Schema(description = "粉丝数")
    private Integer fans;

    @Schema(description = "关注数")
    private Integer following;

    @Schema(description = "获赞数")
    private Integer likes;

    @Schema(description = "收藏数")
    private Integer collectCount;

    @Schema(description = "发帖数")
    private Integer postCount;

    @Schema(description = "草稿数")
    private Integer draftCount;

    @Schema(description = "独立访客数")
    private Integer visitCount;
}
