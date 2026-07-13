package cn.lenmotion.donut.system.mapper;

import cn.lenmotion.donut.system.entity.po.BbsPostHistory;
import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Select;

public interface BbsPostHistoryMapper extends BaseMapper<BbsPostHistory> {

    @Select("""
            select *
            from bbs_post_history
            where user_id = #{userId}
              and post_id = #{postId}
            limit 1
            """)
    BbsPostHistory selectAnyByUserIdAndPostId(@Param("userId") Long userId, @Param("postId") Long postId);
}
