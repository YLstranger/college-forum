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
@Schema(description = "用户关注关系")
@TableName(value = "bbs_user_follow")
@EqualsAndHashCode(callSuper = true)
public class BbsUserFollow extends BasePo {

    @TableField(value = "`tenant_id`")
    @Schema(description = "租户ID")
    private Long tenantId;

    @TableField(value = "`user_id`")
    @Schema(description = "关注人ID")
    private Long userId;

    @TableField(value = "`follow_user_id`")
    @Schema(description = "被关注人ID")
    private Long followUserId;

    @TableField(value = "`create_time`", fill = FieldFill.INSERT)
    @Schema(description = "关注时间")
    private LocalDateTime createTime;
}
