package cn.lenmotion.donut.system.service;

import cn.lenmotion.donut.core.entity.PageResult;
import cn.lenmotion.donut.core.service.DonutService;
import cn.lenmotion.donut.system.entity.po.BbsPostHistory;
import cn.lenmotion.donut.system.entity.query.AppPostHistoryQuery;
import cn.lenmotion.donut.system.entity.vo.app.AppPostHistoryVO;

public interface BbsPostHistoryService extends DonutService<BbsPostHistory> {

    Boolean recordHistory(Long userId, Long postId);

    PageResult<AppPostHistoryVO> getHistoryPage(Long userId, AppPostHistoryQuery query);

    Boolean clearHistory(Long userId);
}
