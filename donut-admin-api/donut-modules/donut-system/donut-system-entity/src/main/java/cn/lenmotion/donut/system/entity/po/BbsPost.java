package cn.lenmotion.donut.system.entity.po;

import cn.lenmotion.donut.core.entity.BaseCreatePo;
import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableName;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;
import lombok.EqualsAndHashCode;

import java.time.LocalDateTime;

/**
 * @author scour
 * 发帖管理
 */
@Schema(description = "发帖管理")
@Data
@TableName(value = "bbs_post")
@EqualsAndHashCode(callSuper = true)
public class BbsPost extends BaseCreatePo {

    @TableField(value = "`tenant_id`")
    @Schema(description = "租户ID")
    private Long tenantId;

    @TableField(value = "`forum_id`")
    @Schema(description = "板块ID")
    private Long forumId;

    @TableField(exist = false)
    @Schema(description = "板块名称")
    private String forumName;

    @TableField(value = "`title`")
    @Schema(description = "帖子标题")
    private String title;

    @TableField(value = "`content`")
    @Schema(description = "帖子正文")
    private String content;

    @TableField(value = "`content_html`")
    @Schema(description = "帖子正文HTML源码")
    private String contentHtml;

    @TableField(value = "`cover_image`")
    @Schema(description = "封面图URL")
    private String coverImage;

    @TableField(value = "`view_count`")
    @Schema(description = "浏览量")
    private Integer viewCount;

    @TableField(value = "`like_count`")
    @Schema(description = "点赞数")
    private Integer likeCount;

    @TableField(value = "`comment_count`")
    @Schema(description = "评论数")
    private Integer commentCount;

    @TableField(exist = false)
    @Schema(description = "收藏数")
    private Integer collectCount;

    @TableField(value = "`is_top`")
    @Schema(description = "是否置顶")
    private Boolean isTop;

    @TableField(value = "`is_essence`")
    @Schema(description = "是否精华")
    private Boolean isEssence;

    @TableField(value = "`status`")
    @Schema(description = "帖子状态")
    private Integer status;

    @TableField(value = "`audit_user_id`")
    @Schema(description = "审核人ID")
    private Long auditUserId;

    @TableField(value = "`audit_time`")
    @Schema(description = "审核时间")
    private LocalDateTime auditTime;

    @TableField(value = "`audit_remark`")
    @Schema(description = "审核备注")
    private String auditRemark;

    @TableField(value = "`deleted`")
    @Schema(description = "删除标志")
    private Boolean deleted;
}
