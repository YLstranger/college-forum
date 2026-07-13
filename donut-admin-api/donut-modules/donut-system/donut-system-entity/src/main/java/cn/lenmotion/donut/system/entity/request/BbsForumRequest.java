package cn.lenmotion.donut.system.entity.request;

import cn.lenmotion.donut.core.entity.BasePo;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;
import lombok.EqualsAndHashCode;

/**
 * @author 1
 */
@Data
@EqualsAndHashCode(callSuper = true)
@Schema(description = "论坛板块管理请求对象")
public class BbsForumRequest extends BasePo {

    @Schema(description = "租户ID（逻辑外键，关联sys_tenant.tenant_id，业务层校验租户存在性）")
    private Long tenantId;

    @Schema(description = "板块名称（同租户内唯一，业务层通过uk_tenant_forum_name保证）")
    private String forumName;

    @Schema(description = "板块描述")
    private String description;

    @Schema(description = "板块图标URL（如图片路径/图标类名）")
    private String icon;

    @Schema(description = "排序序号（数值越小越靠前）")
    private Integer sortOrder;

    @Schema(description = "板块状态（0-启用，1-禁用）")
    private Integer status;

}
