package cn.lenmotion.donut.system.entity.vo.app;

import cn.lenmotion.donut.core.constants.BaseConstants;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;
import org.dromara.core.trans.anno.Trans;
import org.dromara.core.trans.constant.TransType;

import java.time.LocalDateTime;

@Data
@Schema(description = "App帖子浏览历史")
public class AppPostHistoryVO {

    private Long id;

    private Long postId;

    private Long forumId;

    private String forumName;

    private String title;

    private String content;

    @Trans(type = TransType.AUTO_TRANS, key = BaseConstants.STORAGE_NAMESPACE, ref = "coverUrl")
    private String coverImage;

    private String coverUrl;

    private Long authorId;

    private String authorName;

    private Integer viewCount;

    private Integer likeCount;

    private Integer commentCount;

    private Integer collectCount;

    private LocalDateTime createTime;

    private LocalDateTime viewedAt;

    private Integer historyViewCount;
}
