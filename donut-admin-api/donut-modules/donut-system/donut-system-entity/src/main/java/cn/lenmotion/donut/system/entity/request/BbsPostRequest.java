package cn.lenmotion.donut.system.entity.request;

import cn.lenmotion.donut.core.entity.BasePo;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;
import lombok.EqualsAndHashCode;

import java.time.LocalDateTime;

/**
 * @author scour
 */
@Data
@EqualsAndHashCode(callSuper = true)
@Schema(description = "发帖管理请求对象")
public class BbsPostRequest extends BasePo {

    @Schema(description = "租户ID")
    private Long tenantId;

    @Schema(description = "板块ID")
    private Long forumId;

    @Schema(description = "帖子标题")
    private String title;

    @Schema(description = "帖子正文")
    private String content;

    @Schema(description = "帖子正文HTML源码")
    private String contentHtml;

    @Schema(description = "封面图URL")
    private String coverImage;

    @Schema(description = "浏览量")
    private Integer viewCount;

    @Schema(description = "点赞数")
    private Integer likeCount;

    @Schema(description = "评论数")
    private Integer commentCount;

    @Schema(description = "是否置顶（0-否，1-是）")
    private Boolean isTop;

    @Schema(description = "是否精华帖（0-否，1-是）")
    private Boolean isEssence;

    @Schema(description = "帖子状态（0-草稿，1-待审核，2-已发布，3-已驳回，4-已删除）")
    private Integer status;

    @Schema(description = "审核人ID")
    private Long auditUserId;

    @Schema(description = "审核时间")
    private LocalDateTime auditTime;

    @Schema(description = "审核备注")
    private String auditRemark;

}
