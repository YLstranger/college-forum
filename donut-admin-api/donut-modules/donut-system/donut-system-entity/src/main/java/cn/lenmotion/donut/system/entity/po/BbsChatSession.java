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
@Schema(description = "聊天会话")
@TableName(value = "bbs_chat_session")
@EqualsAndHashCode(callSuper = true)
public class BbsChatSession extends BasePo {

    @TableField(value = "`tenant_id`")
    private Long tenantId;

    @TableField(value = "`user_id`")
    private Long userId;

    @TableField(value = "`target_user_id`")
    private Long targetUserId;

    @TableField(value = "`last_message`")
    private String lastMessage;

    @TableField(value = "`last_message_time`")
    private LocalDateTime lastMessageTime;

    @TableField(value = "`unread_count`")
    private Integer unreadCount;

    @TableLogic
    @TableField(value = "`deleted`")
    private Boolean deleted;

    @TableField(value = "`create_time`", fill = FieldFill.INSERT)
    private LocalDateTime createTime;

    @TableField(value = "`update_time`", fill = FieldFill.INSERT_UPDATE)
    private LocalDateTime updateTime;
}
