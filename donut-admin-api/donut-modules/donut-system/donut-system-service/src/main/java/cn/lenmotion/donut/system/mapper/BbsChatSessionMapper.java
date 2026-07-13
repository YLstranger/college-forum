package cn.lenmotion.donut.system.mapper;

import cn.lenmotion.donut.system.entity.po.BbsChatSession;
import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import org.apache.ibatis.annotations.Param;

public interface BbsChatSessionMapper extends BaseMapper<BbsChatSession> {

    BbsChatSession selectAnyStateSession(@Param("tenantId") Long tenantId,
                                         @Param("userId") Long userId,
                                         @Param("targetUserId") Long targetUserId);

    int restoreDeletedSession(@Param("id") Long id);

    java.util.List<Long> selectPeerUserIds(@Param("tenantId") Long tenantId, @Param("userId") Long userId);
}
