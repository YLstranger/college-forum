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
@Schema(description = "帖子访客记录")
@TableName(value = "bbs_post_visit")
@EqualsAndHashCode(callSuper = true)
public class BbsPostVisit extends BasePo {

    @TableField(value = "`tenant_id`")
    private Long tenantId;

    @TableField(value = "`post_id`")
    private Long postId;

    @TableField(value = "`visitor_user_id`")
    private Long visitorUserId;

    @TableField(value = "`first_visit_time`", fill = FieldFill.INSERT)
    private LocalDateTime firstVisitTime;

    @TableField(value = "`last_visit_time`", fill = FieldFill.INSERT_UPDATE)
    private LocalDateTime lastVisitTime;

    @TableField(value = "`visit_count`")
    private Integer visitCount;
}
