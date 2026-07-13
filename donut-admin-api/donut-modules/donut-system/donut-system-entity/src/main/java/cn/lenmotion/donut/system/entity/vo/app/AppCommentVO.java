package cn.lenmotion.donut.system.entity.vo.app;

import cn.lenmotion.donut.core.constants.BaseConstants;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;
import org.dromara.core.trans.anno.Trans;
import org.dromara.core.trans.constant.TransType;

import java.time.LocalDateTime;
import java.util.List;

@Data
@Schema(description = "App评论")
public class AppCommentVO {

    private Long id;

    private Long postId;

    private Long parentId;

    private Long rootId;

    private Long replyCommentId;

    private Long replyUserId;

    private String replyUserName;

    private String content;

    private Integer likeCount;

    private Boolean liked;

    private Long authorId;

    private String authorName;

    @Trans(type = TransType.AUTO_TRANS, key = BaseConstants.STORAGE_NAMESPACE, ref = "authorAvatarUrl")
    private String authorAvatar;

    private String authorAvatarUrl;

    private Boolean deletable;

    private Boolean deleted;

    private Integer replyCount;

    private List<AppCommentVO> children;

    private LocalDateTime createTime;
}
