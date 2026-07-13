package cn.lenmotion.donut.system.entity.converter;

import cn.lenmotion.donut.system.entity.po.BbsForum;
import cn.lenmotion.donut.system.entity.request.BbsForumRequest;
import org.mapstruct.Mapper;
import org.mapstruct.ReportingPolicy;
import org.mapstruct.factory.Mappers;

/**
 * @author scour
 */
@Mapper(unmappedTargetPolicy = ReportingPolicy.IGNORE)
public interface BbsForumConverter {

    BbsForumConverter INSTANCE = Mappers.getMapper(BbsForumConverter.class);

    BbsForum toPo(BbsForumRequest request);

}
