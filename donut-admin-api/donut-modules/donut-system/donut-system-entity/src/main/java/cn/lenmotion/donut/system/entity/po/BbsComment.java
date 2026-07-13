package cn.lenmotion.donut.system.entity.po;

import cn.lenmotion.donut.core.entity.BaseCreatePo;
import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableName;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;
import lombok.EqualsAndHashCode;

@Data
@Schema(description = "帖子评论")
@TableName(value = "bbs_comment")
@EqualsAndHashCode(callSuper = true)
public class BbsComment extends BaseCreatePo {

    @TableField(value = "`tenant_id`")
    private Long tenantId;

    @TableField(value = "`post_id`")
    private Long postId;

    @TableField(value = "`parent_id`")
    private Long parentId;

    @TableField(value = "`root_id`")
    private Long rootId;

    @TableField(value = "`reply_comment_id`")
    private Long replyCommentId;

    @TableField(value = "`reply_user_id`")
    private Long replyUserId;

    @TableField(value = "`content`")
    private String content;

    @TableField(value = "`like_count`")
    private Integer likeCount;

    @TableField(value = "`status`")
    private Integer status;

    @TableField(value = "`deleted`")
    private Boolean deleted;
}
