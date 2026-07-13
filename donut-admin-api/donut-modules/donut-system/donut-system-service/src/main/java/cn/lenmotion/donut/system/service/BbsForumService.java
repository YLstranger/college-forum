package cn.lenmotion.donut.system.service;

import cn.lenmotion.donut.core.service.DonutService;
import cn.lenmotion.donut.system.entity.po.BbsForum;
import cn.lenmotion.donut.system.entity.query.BbsForumQuery;
import cn.lenmotion.donut.system.entity.request.BbsForumRequest;
import cn.lenmotion.donut.system.entity.vo.app.AppForumVO;
import com.baomidou.mybatisplus.core.metadata.IPage;

import java.util.List;

/**
 * @author scour
 */
public interface BbsForumService extends DonutService<BbsForum> {

    /**
     * 分页查询
     * @param query 查询条件
     * @return      分页数据
     */
    IPage<BbsForum> selectPageList(BbsForumQuery query);

    /**
     * 新增或修改
     * @param request
     * @return
     */
    Boolean saveOrUpdate(BbsForumRequest request);

    /**
     * App启用板块
     */
    List<AppForumVO> listEnabledForums();

}
