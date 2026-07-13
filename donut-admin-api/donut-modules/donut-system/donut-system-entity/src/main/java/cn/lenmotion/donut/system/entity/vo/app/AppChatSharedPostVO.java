package cn.lenmotion.donut.system.entity.vo.app;

import cn.lenmotion.donut.core.constants.BaseConstants;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;
import org.dromara.core.trans.anno.Trans;
import org.dromara.core.trans.constant.TransType;

@Data
@Schema(description = "Shared post card in chat")
public class AppChatSharedPostVO {

    @Schema(description = "Post id")
    private Long postId;

    @Schema(description = "Post title")
    private String title;

    @Schema(description = "Post summary")
    private String summary;

    @Schema(description = "Forum name")
    private String forumName;

    @Schema(description = "Author name")
    private String authorName;

    @Trans(type = TransType.AUTO_TRANS, key = BaseConstants.STORAGE_NAMESPACE, ref = "coverUrl")
    @Schema(description = "Cover image")
    private String coverImage;

    @Schema(description = "Cover image url")
    private String coverUrl;
}
