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
@Schema(description = "聊天消息")
@TableName(value = "bbs_chat_message")
@EqualsAndHashCode(callSuper = true)
public class BbsChatMessage extends BasePo {

    @TableField(value = "`tenant_id`")
    private Long tenantId;

    @TableField(value = "`session_id`")
    private Long sessionId;

    @TableField(value = "`sender_id`")
    private Long senderId;

    @TableField(value = "`receiver_id`")
    private Long receiverId;

    @TableField(value = "`content`")
    private String content;

    @TableField(value = "`message_type`")
    private Integer messageType;

    @TableField(value = "`biz_type`")
    private Integer bizType;

    @TableField(value = "`biz_id`")
    private Long bizId;

    @TableField(value = "`is_read`")
    private Boolean isRead;

    @TableLogic
    @TableField(value = "`deleted`")
    private Boolean deleted;

    @TableField(value = "`create_time`", fill = FieldFill.INSERT)
    private LocalDateTime createTime;
}
