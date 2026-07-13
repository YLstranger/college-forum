package cn.lenmotion.donut.system.entity.po;

import cn.lenmotion.donut.core.entity.BasePo;
import com.baomidou.mybatisplus.annotation.FieldFill;
import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableLogic;
import com.baomidou.mybatisplus.annotation.TableName;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;
import lombok.EqualsAndHashCode;

import java.time.LocalDateTime;

@Data
@Schema(description = "帖子浏览历史")
@TableName(value = "bbs_post_history")
@EqualsAndHashCode(callSuper = true)
public class BbsPostHistory extends BasePo {

    @TableField(value = "`tenant_id`")
    private Long tenantId;

    @TableField(value = "`user_id`")
    private Long userId;

    @TableField(value = "`post_id`")
    private Long postId;

    @TableField(value = "`first_view_time`")
    private LocalDateTime firstViewTime;

    @TableField(value = "`last_view_time`")
    private LocalDateTime lastViewTime;

    @TableField(value = "`view_count`")
    private Integer viewCount;

    @TableLogic
    @TableField(value = "`deleted`")
    private Boolean deleted;

    @TableField(value = "`create_by`", fill = FieldFill.INSERT)
    private String createBy;

    @TableField(value = "`create_time`", fill = FieldFill.INSERT)
    private LocalDateTime createTime;

    @TableField(value = "`update_by`", fill = FieldFill.INSERT_UPDATE)
    private String updateBy;

    @TableField(value = "`update_time`", fill = FieldFill.INSERT_UPDATE)
    private LocalDateTime updateTime;

    @TableField(value = "`remark`")
    private String remark;
}
