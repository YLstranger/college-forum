package cn.lenmotion.donut.system.entity.query;

import cn.lenmotion.donut.core.entity.BasePageQuery;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;
import lombok.EqualsAndHashCode;

@Data
@EqualsAndHashCode(callSuper = true)
@Schema(description = "App 帖子分页查询")
public class AppPostQuery extends BasePageQuery {

    @Schema(description = "作者ID")
    private Long authorId;

    @Schema(description = "板块ID")
    private Long forumId;

    @Schema(description = "场景类型：today/second-hand/active")
    private String scene;

    @Schema(description = "排序方式：latest/hot/essence")
    private String sort = "latest";
}
