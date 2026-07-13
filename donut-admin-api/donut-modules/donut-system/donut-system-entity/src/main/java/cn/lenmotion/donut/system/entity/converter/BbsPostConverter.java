package cn.lenmotion.donut.system.entity.converter;

import cn.lenmotion.donut.system.entity.po.BbsPost;
import cn.lenmotion.donut.system.entity.request.BbsPostRequest;
import org.mapstruct.Mapper;
import org.mapstruct.ReportingPolicy;
import org.mapstruct.factory.Mappers;

/**
 * @author scour
 */
@Mapper(unmappedTargetPolicy = ReportingPolicy.IGNORE)
public interface BbsPostConverter {

    BbsPostConverter INSTANCE = Mappers.getMapper(BbsPostConverter.class);

    BbsPost toPo(BbsPostRequest request);

}
