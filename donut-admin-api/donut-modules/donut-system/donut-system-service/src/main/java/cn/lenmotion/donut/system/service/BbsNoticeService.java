package cn.lenmotion.donut.system.service;

import cn.lenmotion.donut.core.entity.PageResult;
import cn.lenmotion.donut.core.service.DonutService;
import cn.lenmotion.donut.system.entity.po.BbsNotice;
import cn.lenmotion.donut.system.entity.query.AppNoticeQuery;
import cn.lenmotion.donut.system.entity.vo.app.AppNoticeUnreadVO;
import cn.lenmotion.donut.system.entity.vo.app.AppNoticeVO;

public interface BbsNoticeService extends DonutService<BbsNotice> {

    void createNotice(Long userId, Long senderId, Integer noticeType, String title, String content, Integer bizType, Long bizId);

    PageResult<AppNoticeVO> getNoticePage(Long userId, AppNoticeQuery query);

    AppNoticeUnreadVO getUnreadCount(Long userId);

    Boolean readNotice(Long userId, Long noticeId);

    Boolean readAllNotice(Long userId, String type);
}
