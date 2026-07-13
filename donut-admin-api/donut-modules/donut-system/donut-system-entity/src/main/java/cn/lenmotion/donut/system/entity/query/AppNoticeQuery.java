package cn.lenmotion.donut.system.entity.query;

import cn.lenmotion.donut.core.entity.BasePageQuery;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;
import lombok.EqualsAndHashCode;

@Data
@EqualsAndHashCode(callSuper = true)
@Schema(description = "App通知查询")
public class AppNoticeQuery extends BasePageQuery {

    @Schema(description = "通知类型 mention/like/system")
    private String type;
}
