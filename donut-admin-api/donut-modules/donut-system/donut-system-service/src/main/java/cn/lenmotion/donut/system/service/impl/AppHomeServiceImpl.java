package cn.lenmotion.donut.system.service.impl;

import cn.hutool.core.collection.CollUtil;
import cn.lenmotion.donut.system.entity.po.BbsForum;
import cn.lenmotion.donut.system.entity.po.BbsPost;
import cn.lenmotion.donut.system.entity.vo.app.AppHomeMetricsVO;
import cn.lenmotion.donut.system.mapper.BbsForumMapper;
import cn.lenmotion.donut.system.mapper.BbsPostMapper;
import cn.lenmotion.donut.system.service.AppHomeService;
import com.baomidou.mybatisplus.core.toolkit.Wrappers;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;

@Service
@RequiredArgsConstructor
public class AppHomeServiceImpl implements AppHomeService {

    private static final int STATUS_PUBLISHED = 2;
    private static final int FORUM_STATUS_ENABLED = 0;

    private final BbsPostMapper bbsPostMapper;
    private final BbsForumMapper bbsForumMapper;

    @Override
    public AppHomeMetricsVO getMetrics(Long tenantId) {
        AppHomeMetricsVO vo = new AppHomeMetricsVO();
        LocalDateTime todayStart = LocalDate.now().atStartOfDay();

        vo.setTodayPostCount(Math.toIntExact(bbsPostMapper.selectCount(Wrappers.<BbsPost>lambdaQuery()
                .eq(BbsPost::getStatus, STATUS_PUBLISHED)
                .ge(BbsPost::getCreateTime, todayStart))));
        vo.setCampusHotCount(countCampusHotPosts());
        vo.setSecondHandNewCount(countSecondHandNewPosts(todayStart));
        return vo;
    }

    private int countCampusHotPosts() {
        LocalDateTime start = LocalDateTime.now().minusHours(24);
        return Math.toIntExact(bbsPostMapper.selectCount(Wrappers.<BbsPost>lambdaQuery()
                .eq(BbsPost::getStatus, STATUS_PUBLISHED)
                .ge(BbsPost::getCreateTime, start)
                .and(wrapper -> wrapper.gt(BbsPost::getCommentCount, 0)
                        .or()
                        .gt(BbsPost::getLikeCount, 0)
                        .or()
                        .gt(BbsPost::getViewCount, 0))));
    }

    private int countSecondHandNewPosts(LocalDateTime todayStart) {
        List<Long> forumIds = bbsForumMapper.selectList(Wrappers.<BbsForum>lambdaQuery()
                        .eq(BbsForum::getStatus, FORUM_STATUS_ENABLED)
                        .and(wrapper -> wrapper.like(BbsForum::getForumName, "二手")
                                .or()
                                .like(BbsForum::getForumName, "闲置")))
                .stream()
                .map(BbsForum::getId)
                .toList();
        if (CollUtil.isEmpty(forumIds)) {
            return 0;
        }
        return Math.toIntExact(bbsPostMapper.selectCount(Wrappers.<BbsPost>lambdaQuery()
                .in(BbsPost::getForumId, forumIds)
                .eq(BbsPost::getStatus, STATUS_PUBLISHED)
                .ge(BbsPost::getCreateTime, todayStart)));
    }

}
