package cn.lenmotion.donut.system.service.impl;

import cn.hutool.core.util.ObjUtil;
import cn.hutool.core.util.StrUtil;
import cn.lenmotion.donut.core.service.impl.DonutServiceImpl;
import cn.lenmotion.donut.system.entity.converter.BbsForumConverter;
import cn.lenmotion.donut.system.entity.po.BbsForum;
import cn.lenmotion.donut.system.entity.po.BbsPost;
import cn.lenmotion.donut.system.entity.query.BbsForumQuery;
import cn.lenmotion.donut.system.entity.request.BbsForumRequest;
import cn.lenmotion.donut.system.entity.vo.app.AppForumVO;
import cn.lenmotion.donut.system.mapper.BbsForumMapper;
import cn.lenmotion.donut.system.mapper.BbsPostMapper;
import cn.lenmotion.donut.system.service.BbsForumService;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.core.toolkit.Wrappers;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.List;

/**
 * @author scour
 */
@Service
@RequiredArgsConstructor
public class BbsForumServiceImpl extends DonutServiceImpl<BbsForumMapper, BbsForum> implements BbsForumService {

    private static final int STATUS_PUBLISHED = 2;

    private final BbsPostMapper bbsPostMapper;

    @Override
    public IPage<BbsForum> selectPageList(BbsForumQuery query) {
        String status = query.getStatus();
        Integer statusCode = StrUtil.isNotBlank(status) ? Integer.valueOf(status) : null;
        LambdaQueryWrapper<BbsForum> queryWrapper = Wrappers.<BbsForum>lambdaQuery()
                .eq(ObjUtil.isNotEmpty(query.getTenantId()), BbsForum::getTenantId, query.getTenantId())
                .like(StrUtil.isNotBlank(query.getForumName()), BbsForum::getForumName, query.getForumName())
                .like(StrUtil.isNotBlank(query.getDescription()), BbsForum::getDescription, query.getDescription())
                .eq(StrUtil.isNotBlank(query.getIcon()), BbsForum::getIcon, query.getIcon())
                .eq(ObjUtil.isNotEmpty(query.getSortOrder()), BbsForum::getSortOrder, query.getSortOrder())
                .eq(ObjUtil.isNotNull(statusCode), BbsForum::getStatus, statusCode)
                .orderByAsc(BbsForum::getSortOrder)
                .orderByDesc(BbsForum::getCreateTime);
        return this.page(query.toPage(), queryWrapper);
    }

    @Override
    public Boolean saveOrUpdate(BbsForumRequest request) {
        var bbsForum = BbsForumConverter.INSTANCE.toPo(request);
        return super.saveOrUpdate(bbsForum);
    }

    @Override
    public List<AppForumVO> listEnabledForums() {
        return this.list(Wrappers.<BbsForum>lambdaQuery()
                        .eq(BbsForum::getStatus, 0)
                        .orderByAsc(BbsForum::getSortOrder)
                        .orderByDesc(BbsForum::getCreateTime))
                .stream()
                .map(item -> {
                    AppForumVO vo = new AppForumVO();
                    vo.setId(item.getId());
                    vo.setForumName(item.getForumName());
                    vo.setDescription(item.getDescription());
                    vo.setIcon(item.getIcon());
                    if (StrUtil.startWithAny(StrUtil.blankToDefault(item.getIcon(), ""), "http://", "https://")) {
                        vo.setIconUrl(item.getIcon());
                    }
                    vo.setSortOrder(item.getSortOrder());
                    Integer postCount = item.getPostCount();
                    if (postCount == null) {
                        postCount = Math.toIntExact(bbsPostMapper.selectCount(
                                Wrappers.<BbsPost>lambdaQuery()
                                        .eq(BbsPost::getForumId, item.getId())
                                        .eq(BbsPost::getStatus, STATUS_PUBLISHED)
                        ));
                    }
                    vo.setPostCount(postCount);
                    return vo;
                })
                .toList();
    }

}
