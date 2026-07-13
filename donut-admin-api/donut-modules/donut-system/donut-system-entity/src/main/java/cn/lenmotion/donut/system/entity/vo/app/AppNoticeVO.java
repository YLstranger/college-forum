package cn.lenmotion.donut.system.entity.vo.app;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import java.time.LocalDateTime;

@Data
@Schema(description = "App通知")
public class AppNoticeVO {

    private Long id;

    private Integer noticeType;

    private String title;

    private String content;

    private Boolean isRead;

    private Long bizId;

    private Integer bizType;

    private LocalDateTime createTime;
}
