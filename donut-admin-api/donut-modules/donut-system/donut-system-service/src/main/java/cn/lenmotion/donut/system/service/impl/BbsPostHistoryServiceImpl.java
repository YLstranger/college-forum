package cn.lenmotion.donut.system.service.impl;

import cn.hutool.core.util.StrUtil;
import cn.lenmotion.donut.core.entity.PageResult;
import cn.lenmotion.donut.core.service.impl.DonutServiceImpl;
import cn.lenmotion.donut.core.utils.AssertUtils;
import cn.lenmotion.donut.core.utils.PageUtils;
import cn.lenmotion.donut.system.entity.po.*;
import cn.lenmotion.donut.system.entity.query.AppPostHistoryQuery;
import cn.lenmotion.donut.system.entity.vo.app.AppPostHistoryVO;
import cn.lenmotion.donut.system.mapper.BbsForumMapper;
import cn.lenmotion.donut.system.mapper.BbsPostCollectMapper;
import cn.lenmotion.donut.system.mapper.BbsPostHistoryMapper;
import cn.lenmotion.donut.system.mapper.BbsPostMapper;
import cn.lenmotion.donut.system.service.BbsPostHistoryService;
import cn.lenmotion.donut.system.service.SysUserService;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.core.toolkit.Wrappers;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.function.Function;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class BbsPostHistoryServiceImpl extends DonutServiceImpl<BbsPostHistoryMapper, BbsPostHistory> implements BbsPostHistoryService {

    private static final int STATUS_PUBLISHED = 2;

    private final BbsPostMapper bbsPostMapper;
    private final BbsForumMapper bbsForumMapper;
    private final SysUserService sysUserService;
    private final BbsPostCollectMapper bbsPostCollectMapper;
    private final BbsPostHistoryMapper bbsPostHistoryMapper;

    @Override
    @Transactional(rollbackFor = Exception.class)
    public Boolean recordHistory(Long userId, Long postId) {
        BbsPost post = bbsPostMapper.selectById(postId);
        AssertUtils.notNull(post, "帖子不存在");
        AssertUtils.equals(post.getStatus(), STATUS_PUBLISHED, "帖子不存在或不可浏览");

        LocalDateTime now = LocalDateTime.now();
        BbsPostHistory history = this.getOne(Wrappers.<BbsPostHistory>lambdaQuery()
                .eq(BbsPostHistory::getUserId, userId)
                .eq(BbsPostHistory::getPostId, postId)
                .last("limit 1"));

        if (history == null) {
            BbsPostHistory deletedHistory = bbsPostHistoryMapper.selectAnyByUserIdAndPostId(userId, postId);
            if (deletedHistory != null) {
                deletedHistory.setDeleted(Boolean.FALSE);
                deletedHistory.setLastViewTime(now);
                deletedHistory.setViewCount(defaultInt(deletedHistory.getViewCount()) + 1);
                return this.updateById(deletedHistory);
            }
        }

        if (history == null) {
            BbsPostHistory entity = new BbsPostHistory();
            entity.setUserId(userId);
            entity.setPostId(postId);
            entity.setFirstViewTime(now);
            entity.setLastViewTime(now);
            entity.setViewCount(1);
            entity.setDeleted(Boolean.FALSE);
            return this.save(entity);
        }

        history.setLastViewTime(now);
        history.setViewCount(defaultInt(history.getViewCount()) + 1);
        history.setDeleted(Boolean.FALSE);
        return this.updateById(history);
    }

    @Override
    public PageResult<AppPostHistoryVO> getHistoryPage(Long userId, AppPostHistoryQuery query) {
        IPage<BbsPostHistory> page = this.page(query.toPage(), Wrappers.<BbsPostHistory>lambdaQuery()
                .eq(BbsPostHistory::getUserId, userId)
                .orderByDesc(BbsPostHistory::getLastViewTime)
                .orderByDesc(BbsPostHistory::getUpdateTime));

        List<BbsPostHistory> records = page.getRecords();
        List<Long> postIds = records.stream().map(BbsPostHistory::getPostId).filter(Objects::nonNull).distinct().toList();
        Map<Long, BbsPost> postMap = postIds.isEmpty()
                ? Map.of()
                : bbsPostMapper.selectBatchIds(postIds).stream().collect(Collectors.toMap(BbsPost::getId, Function.identity()));

        List<Long> forumIds = postMap.values().stream().map(BbsPost::getForumId).filter(Objects::nonNull).distinct().toList();
        Map<Long, BbsForum> forumMap = forumIds.isEmpty()
                ? Map.of()
                : bbsForumMapper.selectBatchIds(forumIds).stream().collect(Collectors.toMap(BbsForum::getId, Function.identity()));

        List<Long> authorIds = postMap.values().stream()
                .map(BbsPost::getCreateBy)
                .filter(StrUtil::isNotBlank)
                .filter(StrUtil::isNumeric)
                .map(Long::valueOf)
                .distinct()
                .toList();
        Map<Long, SysUser> userMap = authorIds.isEmpty()
                ? Map.of()
                : sysUserService.listByIds(authorIds).stream().collect(Collectors.toMap(SysUser::getId, Function.identity()));

        List<AppPostHistoryVO> voList = records.stream()
                .map(history -> toHistoryVO(history, postMap, forumMap, userMap))
                .filter(Objects::nonNull)
                .toList();

        return PageUtils.getPageResult(new Page<AppPostHistoryVO>(page.getCurrent(), page.getSize(), page.getTotal()).setRecords(voList));
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public Boolean clearHistory(Long userId) {
        return this.remove(Wrappers.<BbsPostHistory>lambdaQuery().eq(BbsPostHistory::getUserId, userId));
    }

    private AppPostHistoryVO toHistoryVO(
            BbsPostHistory history,
            Map<Long, BbsPost> postMap,
            Map<Long, BbsForum> forumMap,
            Map<Long, SysUser> userMap
    ) {
        BbsPost post = postMap.get(history.getPostId());
        if (post == null || !Objects.equals(post.getStatus(), STATUS_PUBLISHED)) {
            return null;
        }

        AppPostHistoryVO vo = new AppPostHistoryVO();
        vo.setId(history.getId());
        vo.setPostId(post.getId());
        vo.setForumId(post.getForumId());
        vo.setTitle(post.getTitle());
        vo.setContent(post.getContent());
        vo.setCoverImage(post.getCoverImage());
        vo.setViewCount(defaultInt(post.getViewCount()));
        vo.setLikeCount(defaultInt(post.getLikeCount()));
        vo.setCommentCount(defaultInt(post.getCommentCount()));
        vo.setCollectCount(countPostCollect(post.getTenantId(), post.getId()));
        vo.setCreateTime(post.getCreateTime());
        vo.setViewedAt(history.getLastViewTime());
        vo.setHistoryViewCount(defaultInt(history.getViewCount()));

        if (post.getForumId() != null) {
            BbsForum forum = forumMap.get(post.getForumId());
            if (forum != null) {
                vo.setForumName(forum.getForumName());
            }
        }

        if (StrUtil.isNotBlank(post.getCreateBy()) && StrUtil.isNumeric(post.getCreateBy())) {
            Long authorId = Long.valueOf(post.getCreateBy());
            vo.setAuthorId(authorId);
            SysUser user = userMap.get(authorId);
            if (user != null) {
                vo.setAuthorName(StrUtil.blankToDefault(user.getNickName(), user.getUsername()));
            }
        }
        return vo;
    }

    private int defaultInt(Integer value) {
        return value == null ? 0 : value;
    }

    private int countPostCollect(Long tenantId, Long postId) {
        return Math.toIntExact(bbsPostCollectMapper.selectCount(Wrappers.<BbsPostCollect>lambdaQuery()
                .eq(BbsPostCollect::getTenantId, tenantId)
                .eq(BbsPostCollect::getPostId, postId)));
    }
}
