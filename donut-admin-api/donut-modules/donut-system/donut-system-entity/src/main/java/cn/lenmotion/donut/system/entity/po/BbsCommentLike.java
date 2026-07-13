package cn.lenmotion.donut.system.entity.po;

import cn.lenmotion.donut.core.entity.BasePo;
import com.baomidou.mybatisplus.annotation.FieldFill;
import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableName;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;
import lombok.EqualsAndHashCode;

import java.time.LocalDateTime;

@Data
@Schema(description = "评论点赞")
@TableName(value = "bbs_comment_like")
@EqualsAndHashCode(callSuper = true)
public class BbsCommentLike extends BasePo {

    @TableField(value = "`tenant_id`")
    private Long tenantId;

    @TableField(value = "`comment_id`")
    private Long commentId;

    @TableField(value = "`user_id`")
    private Long userId;

    @TableField(value = "`create_time`", fill = FieldFill.INSERT)
    private LocalDateTime createTime;
}
