package cn.lenmotion.donut.system.entity.po;

import cn.lenmotion.donut.core.entity.BasePo;
import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableName;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;
import lombok.EqualsAndHashCode;

import java.time.LocalDateTime;

@Data
@TableName("bbs_user_profile")
@EqualsAndHashCode(callSuper = true)
@Schema(description = "论坛用户资料扩展")
public class BbsUserProfile extends BasePo {

    @TableField("tenant_id")
    private Long tenantId;

    @TableField("user_id")
    private Long userId;

    @TableField("bio")
    private String bio;

    @TableField("school")
    private String school;

    @TableField("college")
    private String college;

    @TableField("major")
    private String major;

    @TableField("grade")
    private String grade;

    @TableField("post_count")
    private Integer postCount;

    @TableField("like_count")
    private Integer likeCount;

    @TableField("fans_count")
    private Integer fansCount;

    @TableField("follow_count")
    private Integer followCount;

    @TableField("status")
    private Integer status;

    @TableField("create_time")
    private LocalDateTime createTime;

    @TableField("update_time")
    private LocalDateTime updateTime;

    @TableField("deleted")
    private Integer deleted;
}
