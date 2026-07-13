package cn.lenmotion.donut.system.entity.po;

import cn.lenmotion.donut.core.entity.BaseCreatePo;
import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableName;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;
import lombok.EqualsAndHashCode;

/**
 * @author scour
 * 论坛板块管理
 */
@Schema(description = "论坛板块管理")
@Data
@TableName(value = "bbs_forum")
@EqualsAndHashCode(callSuper = true)
public class BbsForum extends BaseCreatePo {
    @TableField(value = "`tenant_id`")
    @Schema(description = "租户ID（逻辑外键，关联sys_tenant.tenant_id，业务层校验租户存在性）")
    private Long tenantId;

    @TableField(value = "`forum_name`")
    @Schema(description = "板块名称（同租户内唯一，业务层通过uk_tenant_forum_name保证）")
    private String forumName;

    @TableField(value = "`description`")
    @Schema(description = "板块描述")
    private String description;

    @TableField(value = "`icon`")
    @Schema(description = "板块图标URL（如图片路径/图标类名）")
    private String icon;

    @TableField(value = "`sort_order`")
    @Schema(description = "排序序号（数值越小越靠前）")
    private Integer sortOrder;

    @TableField(value = "`post_count`")
    @Schema(description = "帖子数量")
    private Integer postCount;

    @TableField(value = "`status`")
    @Schema(description = "板块状态（0-启用，1-禁用）")
    private Integer status;

    @TableField(value = "`deleted`")
    @Schema(description = "删除标志（0-存在，1-删除，逻辑删除）")
    private Boolean deleted;

}
