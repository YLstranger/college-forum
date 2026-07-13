package cn.lenmotion.donut.system.entity.vo.app;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import java.util.List;

@Data
@Schema(description = "App帖子详情")
public class AppPostDetailVO extends AppPostListVO {

    private String contentHtml;

    private Boolean liked;

    private Boolean collected;

    @Schema(description = "最近点赞用户")
    private List<AppPostLikeUserVO> recentLikeUsers;
}
