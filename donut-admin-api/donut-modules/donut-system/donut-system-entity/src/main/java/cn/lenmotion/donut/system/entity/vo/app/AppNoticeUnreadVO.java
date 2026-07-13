package cn.lenmotion.donut.system.entity.vo.app;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

@Data
@Schema(description = "App通知未读统计")
public class AppNoticeUnreadVO {

    private Integer mention;

    private Integer like;

    private Integer system;
}
