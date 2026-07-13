package cn.lenmotion.donut.system.entity.vo.app;

import cn.lenmotion.donut.core.constants.BaseConstants;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;
import org.dromara.core.trans.anno.Trans;
import org.dromara.core.trans.constant.TransType;

@Data
@Schema(description = "App板块")
public class AppForumVO {

    private Long id;

    private String forumName;

    private String description;

    @Trans(type = TransType.AUTO_TRANS, key = BaseConstants.STORAGE_NAMESPACE, ref = "iconUrl")
    private String icon;

    private String iconUrl;

    private Integer sortOrder;

    private Integer postCount;
}
