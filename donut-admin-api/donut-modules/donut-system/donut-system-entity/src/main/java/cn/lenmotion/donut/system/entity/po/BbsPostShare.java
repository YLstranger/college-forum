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
@Schema(description = "帖子转发记录")
@TableName(value = "bbs_post_share")
@EqualsAndHashCode(callSuper = true)
public class BbsPostShare extends BasePo {

    @TableField(value = "`tenant_id`")
    private Long tenantId;

    @TableField(value = "`post_id`")
    private Long postId;

    @TableField(value = "`user_id`")
    private Long userId;

    @TableField(value = "`target_user_id`")
    private Long targetUserId;

    @TableField(value = "`session_id`")
    private Long sessionId;

    @TableField(value = "`channel`")
    private String channel;

    @TableField(value = "`share_note`")
    private String shareNote;

    @TableField(value = "`create_time`", fill = FieldFill.INSERT)
    private LocalDateTime createTime;
}
