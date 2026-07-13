package cn.lenmotion.donut.system.service.impl;

import cn.hutool.core.util.StrUtil;
import cn.lenmotion.donut.core.entity.PageResult;
import cn.lenmotion.donut.core.service.impl.DonutServiceImpl;
import cn.lenmotion.donut.core.utils.PageUtils;
import cn.lenmotion.donut.system.entity.po.BbsNotice;
import cn.lenmotion.donut.system.entity.query.AppNoticeQuery;
import cn.lenmotion.donut.system.entity.vo.app.AppNoticeUnreadVO;
import cn.lenmotion.donut.system.entity.vo.app.AppNoticeVO;
import cn.lenmotion.donut.system.mapper.BbsNoticeMapper;
import cn.lenmotion.donut.system.service.BbsNoticeService;
import com.baomidou.mybatisplus.core.conditions.update.LambdaUpdateWrapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.core.toolkit.Wrappers;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class BbsNoticeServiceImpl extends DonutServiceImpl<BbsNoticeMapper, BbsNotice> implements BbsNoticeService {

    private static final int TYPE_LIKE = 1;
    private static final int TYPE_COMMENT = 2;
    private static final int TYPE_FOLLOW = 3;
    private static final int TYPE_SYSTEM = 4;
    private static final int TYPE_AUDIT = 5;

    @Override
    public void createNotice(Long userId, Long senderId, Integer noticeType, String title, String content, Integer bizType, Long bizId) {
        if (userId == null) {
            return;
        }
        if (senderId != null && userId.equals(senderId)) {
            return;
        }
        BbsNotice notice = new BbsNotice();
        notice.setUserId(userId);
        notice.setSenderId(senderId);
        notice.setNoticeType(noticeType);
        notice.setTitle(title);
        notice.setContent(content);
        notice.setBizType(bizType);
        notice.setBizId(bizId);
        notice.setIsRead(Boolean.FALSE);
        this.save(notice);
    }

    @Override
    public PageResult<AppNoticeVO> getNoticePage(Long userId, AppNoticeQuery query) {
        List<Integer> noticeTypes = resolveTypes(query.getType());
        IPage<BbsNotice> page = this.page(query.toPage(), Wrappers.<BbsNotice>lambdaQuery()
                .eq(BbsNotice::getUserId, userId)
                .in(!noticeTypes.isEmpty(), BbsNotice::getNoticeType, noticeTypes)
                .orderByDesc(BbsNotice::getCreateTime));
        List<AppNoticeVO> records = page.getRecords().stream().map(notice -> {
            AppNoticeVO vo = new AppNoticeVO();
            vo.setId(notice.getId());
            vo.setNoticeType(notice.getNoticeType());
            vo.setTitle(notice.getTitle());
            vo.setContent(notice.getContent());
            vo.setIsRead(Boolean.TRUE.equals(notice.getIsRead()));
            vo.setBizId(notice.getBizId());
            vo.setBizType(notice.getBizType());
            vo.setCreateTime(notice.getCreateTime());
            return vo;
        }).toList();
        return PageUtils.getPageResult(new Page<AppNoticeVO>(page.getCurrent(), page.getSize(), page.getTotal()).setRecords(records));
    }

    @Override
    public AppNoticeUnreadVO getUnreadCount(Long userId) {
        AppNoticeUnreadVO vo = new AppNoticeUnreadVO();
        vo.setMention((int) this.count(Wrappers.<BbsNotice>lambdaQuery()
                .eq(BbsNotice::getUserId, userId)
                .eq(BbsNotice::getIsRead, false)
                .in(BbsNotice::getNoticeType, TYPE_COMMENT, TYPE_FOLLOW)));
        vo.setLike((int) this.count(Wrappers.<BbsNotice>lambdaQuery()
                .eq(BbsNotice::getUserId, userId)
                .eq(BbsNotice::getIsRead, false)
                .eq(BbsNotice::getNoticeType, TYPE_LIKE)));
        vo.setSystem((int) this.count(Wrappers.<BbsNotice>lambdaQuery()
                .eq(BbsNotice::getUserId, userId)
                .eq(BbsNotice::getIsRead, false)
                .in(BbsNotice::getNoticeType, TYPE_SYSTEM, TYPE_AUDIT)));
        return vo;
    }

    @Override
    public Boolean readNotice(Long userId, Long noticeId) {
        return this.update(Wrappers.<BbsNotice>lambdaUpdate()
                .eq(BbsNotice::getId, noticeId)
                .eq(BbsNotice::getUserId, userId)
                .set(BbsNotice::getIsRead, true));
    }

    @Override
    public Boolean readAllNotice(Long userId, String type) {
        List<Integer> noticeTypes = resolveTypes(type);
        LambdaUpdateWrapper<BbsNotice> wrapper = Wrappers.<BbsNotice>lambdaUpdate()
                .eq(BbsNotice::getUserId, userId)
                .eq(BbsNotice::getIsRead, false)
                .set(BbsNotice::getIsRead, true);
        if (!noticeTypes.isEmpty()) {
            wrapper.in(BbsNotice::getNoticeType, noticeTypes);
        }
        return this.update(wrapper);
    }

    private List<Integer> resolveTypes(String type) {
        if (StrUtil.isBlank(type)) {
            return List.of();
        }
        return switch (type) {
            case "like" -> List.of(TYPE_LIKE);
            case "mention" -> List.of(TYPE_COMMENT, TYPE_FOLLOW);
            case "system" -> List.of(TYPE_SYSTEM, TYPE_AUDIT);
            default -> List.of();
        };
    }
}
