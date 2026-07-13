package cn.lenmotion.donut.system.entity.vo.app;

import cn.lenmotion.donut.core.constants.BaseConstants;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;
import org.dromara.core.trans.anno.Trans;
import org.dromara.core.trans.constant.TransType;

import java.time.LocalDateTime;

@Data
@Schema(description = "App帖子列表项")
public class AppPostListVO {

    private Long id;

    private Long forumId;

    private String forumName;

    private String title;

    private String content;

    @Trans(type = TransType.AUTO_TRANS, key = BaseConstants.STORAGE_NAMESPACE, ref = "coverUrl")
    private String coverImage;

    private String coverUrl;

    private Long authorId;

    private String authorName;

    @Trans(type = TransType.AUTO_TRANS, key = BaseConstants.STORAGE_NAMESPACE, ref = "authorAvatarUrl")
    private String authorAvatar;

    private String authorAvatarUrl;

    private Boolean authorFollowed;

    private Integer viewCount;

    private Integer likeCount;

    private Integer commentCount;

    private Integer collectCount;

    private Boolean liked;

    private Boolean collected;

    private Boolean isTop;

    private Boolean isEssence;

    private LocalDateTime createTime;
}
