package cn.lenmotion.donut.system.service.impl;

import cn.hutool.core.util.StrUtil;
import cn.lenmotion.donut.core.entity.PageResult;
import cn.lenmotion.donut.core.service.impl.DonutServiceImpl;
import cn.lenmotion.donut.core.utils.AssertUtils;
import cn.lenmotion.donut.core.utils.PageUtils;
import cn.lenmotion.donut.system.entity.po.BbsNotice;
import cn.lenmotion.donut.system.entity.po.BbsUserFollow;
import cn.lenmotion.donut.system.entity.po.SysUser;
import cn.lenmotion.donut.system.entity.query.AppUserRelationQuery;
import cn.lenmotion.donut.system.entity.vo.app.AppUserRelationVO;
import cn.lenmotion.donut.system.mapper.BbsNoticeMapper;
import cn.lenmotion.donut.system.mapper.BbsUserFollowMapper;
import cn.lenmotion.donut.system.service.BbsNoticeService;
import cn.lenmotion.donut.system.service.BbsUserFollowService;
import cn.lenmotion.donut.system.service.SysUserService;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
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
import java.util.Set;
import java.util.function.Function;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class BbsUserFollowServiceImpl extends DonutServiceImpl<BbsUserFollowMapper, BbsUserFollow> implements BbsUserFollowService {

    private static final String USER_STATUS_NORMAL = "0";
    private static final int FOLLOW_NOTICE_TYPE = 3;
    private static final int FOLLOW_NOTICE_BIZ_TYPE = 3;
    private static final long FOLLOW_NOTICE_COOLDOWN_HOURS = 1L;

    private final SysUserService sysUserService;
    private final BbsNoticeService bbsNoticeService;
    private final BbsNoticeMapper bbsNoticeMapper;

    @Override
    @Transactional(rollbackFor = Exception.class)
    public Boolean follow(Long userId, Long followUserId) {
        AssertUtils.notNull(userId, "用户未登录");
        AssertUtils.notNull(followUserId, "被关注用户不能为空");
        AssertUtils.notEquals(userId, followUserId, "不能关注自己");

        SysUser user = requireUser(userId);
        SysUser followUser = requireUser(followUserId);
        AssertUtils.equals(user.getTenantId(), followUser.getTenantId(), "不能跨租户关注用户");

        BbsUserFollow exists = this.getOne(Wrappers.<BbsUserFollow>lambdaQuery()
                .eq(BbsUserFollow::getTenantId, user.getTenantId())
                .eq(BbsUserFollow::getUserId, userId)
                .eq(BbsUserFollow::getFollowUserId, followUserId)
                .last("limit 1"));
        if (exists != null) {
            return Boolean.TRUE;
        }

        BbsUserFollow follow = new BbsUserFollow();
        follow.setUserId(userId);
        follow.setFollowUserId(followUserId);
        boolean saved = this.save(follow);
        if (saved && shouldCreateFollowNotice(followUserId, userId)) {
            bbsNoticeService.createNotice(followUserId, userId, 3, "你有了新的关注者", StrUtil.blankToDefault(user.getNickName(), user.getUsername()) + " 关注了你", 3, userId);
        }
        return saved;
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public Boolean unfollow(Long userId, Long followUserId) {
        AssertUtils.notNull(userId, "用户未登录");
        AssertUtils.notNull(followUserId, "被关注用户不能为空");
        SysUser user = requireUser(userId);
        return this.remove(Wrappers.<BbsUserFollow>lambdaQuery()
                .eq(BbsUserFollow::getTenantId, user.getTenantId())
                .eq(BbsUserFollow::getUserId, userId)
                .eq(BbsUserFollow::getFollowUserId, followUserId));
    }

    @Override
    public PageResult<AppUserRelationVO> getFollowers(Long targetUserId, Long currentUserId, AppUserRelationQuery query) {
        SysUser targetUser = requireUser(targetUserId);
        IPage<BbsUserFollow> page = this.page(query.toPage(), Wrappers.<BbsUserFollow>lambdaQuery()
                .eq(BbsUserFollow::getTenantId, targetUser.getTenantId())
                .eq(BbsUserFollow::getFollowUserId, targetUserId)
                .orderByDesc(BbsUserFollow::getCreateTime));

        List<Long> relationUserIds = page.getRecords().stream()
                .map(BbsUserFollow::getUserId)
                .distinct()
                .toList();
        Map<Long, SysUser> userMap = getUserMap(relationUserIds);
        Set<Long> followedIds = getFollowedIds(currentUserId, relationUserIds);

        List<AppUserRelationVO> records = page.getRecords().stream()
                .map(item -> toRelationVO(item, item.getUserId(), userMap, followedIds))
                .filter(Objects::nonNull)
                .toList();
        return PageUtils.getPageResult(new Page<AppUserRelationVO>(page.getCurrent(), page.getSize(), page.getTotal()).setRecords(records));
    }

    @Override
    public PageResult<AppUserRelationVO> getFollowing(Long targetUserId, Long currentUserId, AppUserRelationQuery query) {
        SysUser targetUser = requireUser(targetUserId);
        IPage<BbsUserFollow> page = this.page(query.toPage(), Wrappers.<BbsUserFollow>lambdaQuery()
                .eq(BbsUserFollow::getTenantId, targetUser.getTenantId())
                .eq(BbsUserFollow::getUserId, targetUserId)
                .orderByDesc(BbsUserFollow::getCreateTime));

        List<Long> relationUserIds = page.getRecords().stream()
                .map(BbsUserFollow::getFollowUserId)
                .distinct()
                .toList();
        Map<Long, SysUser> userMap = getUserMap(relationUserIds);
        Set<Long> followedIds = getFollowedIds(currentUserId, relationUserIds);

        List<AppUserRelationVO> records = page.getRecords().stream()
                .map(item -> toRelationVO(item, item.getFollowUserId(), userMap, followedIds))
                .filter(Objects::nonNull)
                .toList();
        return PageUtils.getPageResult(new Page<AppUserRelationVO>(page.getCurrent(), page.getSize(), page.getTotal()).setRecords(records));
    }

    @Override
    public int countFollowers(Long userId) {
        SysUser user = requireUser(userId);
        return Math.toIntExact(this.count(Wrappers.<BbsUserFollow>lambdaQuery()
                .eq(BbsUserFollow::getTenantId, user.getTenantId())
                .eq(BbsUserFollow::getFollowUserId, userId)));
    }

    @Override
    public int countFollowing(Long userId) {
        SysUser user = requireUser(userId);
        return Math.toIntExact(this.count(Wrappers.<BbsUserFollow>lambdaQuery()
                .eq(BbsUserFollow::getTenantId, user.getTenantId())
                .eq(BbsUserFollow::getUserId, userId)));
    }

    private AppUserRelationVO toRelationVO(BbsUserFollow item, Long relationUserId, Map<Long, SysUser> userMap, Set<Long> followedIds) {
        SysUser user = userMap.get(relationUserId);
        if (user == null) {
            return null;
        }
        AppUserRelationVO vo = new AppUserRelationVO();
        vo.setId(user.getId());
        vo.setUsername(user.getUsername());
        vo.setNickName(StrUtil.blankToDefault(user.getNickName(), user.getUsername()));
        vo.setAvatar(user.getAvatar());
        vo.setBio(StrUtil.blankToDefault(user.getRemark(), "这个同学还没有留下简介"));
        vo.setMajor(StrUtil.blankToDefault(user.getUserCode(), "campus"));
        vo.setFollowed(followedIds.contains(user.getId()));
        vo.setCreateTime(item.getCreateTime());
        return vo;
    }

    private Map<Long, SysUser> getUserMap(List<Long> userIds) {
        if (userIds.isEmpty()) {
            return Map.of();
        }
        LambdaQueryWrapper<SysUser> queryWrapper = Wrappers.<SysUser>lambdaQuery()
                .in(SysUser::getId, userIds)
                .eq(SysUser::getDeleted, 0)
                .eq(SysUser::getStatus, USER_STATUS_NORMAL);
        return sysUserService.list(queryWrapper).stream()
                .collect(Collectors.toMap(SysUser::getId, Function.identity()));
    }

    private Set<Long> getFollowedIds(Long currentUserId, List<Long> relationUserIds) {
        if (currentUserId == null || relationUserIds.isEmpty()) {
            return Set.of();
        }
        SysUser currentUser = requireUser(currentUserId);
        return this.list(Wrappers.<BbsUserFollow>lambdaQuery()
                        .eq(BbsUserFollow::getTenantId, currentUser.getTenantId())
                        .eq(BbsUserFollow::getUserId, currentUserId)
                        .in(BbsUserFollow::getFollowUserId, relationUserIds))
                .stream()
                .map(BbsUserFollow::getFollowUserId)
                .collect(Collectors.toSet());
    }

    private SysUser requireUser(Long userId) {
        SysUser user = sysUserService.getById(userId);
        AssertUtils.notNull(user, "用户不存在");
        AssertUtils.equals(user.getDeleted(), 0, "用户不存在");
        return user;
    }
    private boolean shouldCreateFollowNotice(Long receiverId, Long senderId) {
        LocalDateTime threshold = LocalDateTime.now().minusHours(FOLLOW_NOTICE_COOLDOWN_HOURS);
        BbsNotice recentNotice = bbsNoticeMapper.selectOne(Wrappers.<BbsNotice>lambdaQuery()
                .eq(BbsNotice::getUserId, receiverId)
                .eq(BbsNotice::getSenderId, senderId)
                .eq(BbsNotice::getNoticeType, FOLLOW_NOTICE_TYPE)
                .eq(BbsNotice::getBizType, FOLLOW_NOTICE_BIZ_TYPE)
                .ge(BbsNotice::getCreateTime, threshold)
                .orderByDesc(BbsNotice::getCreateTime)
                .last("limit 1"));
        return recentNotice == null;
    }
}
