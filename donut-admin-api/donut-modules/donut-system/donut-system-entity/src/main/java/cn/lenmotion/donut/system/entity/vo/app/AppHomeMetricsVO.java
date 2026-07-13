package cn.lenmotion.donut.system.entity.vo.app;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

@Data
@Schema(description = "App首页统计")
public class AppHomeMetricsVO {

    @Schema(description = "今日新帖数")
    private Integer todayPostCount;

    @Schema(description = "校园热聊数")
    private Integer campusHotCount;

    @Schema(description = "二手上新数")
    private Integer secondHandNewCount;
}
