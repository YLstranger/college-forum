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
@Schema(description = "论坛通知")
@TableName(value = "bbs_notice")
@EqualsAndHashCode(callSuper = true)
public class BbsNotice extends BasePo {

    @TableField(value = "`tenant_id`")
    private Long tenantId;

    @TableField(value = "`user_id`")
    private Long userId;

    @TableField(value = "`sender_id`")
    private Long senderId;

    @TableField(value = "`notice_type`")
    private Integer noticeType;

    @TableField(value = "`title`")
    private String title;

    @TableField(value = "`content`")
    private String content;

    @TableField(value = "`biz_type`")
    private Integer bizType;

    @TableField(value = "`biz_id`")
    private Long bizId;

    @TableField(value = "`is_read`")
    private Boolean isRead;

    @TableField(value = "`create_time`", fill = FieldFill.INSERT)
    private LocalDateTime createTime;
}
