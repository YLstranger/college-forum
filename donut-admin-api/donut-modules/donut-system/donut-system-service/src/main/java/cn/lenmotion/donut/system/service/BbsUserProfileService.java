package cn.lenmotion.donut.system.service;

import cn.lenmotion.donut.core.service.DonutService;
import cn.lenmotion.donut.system.entity.po.BbsUserProfile;

public interface BbsUserProfileService extends DonutService<BbsUserProfile> {

    Boolean updateBio(Long userId, String bio);
}
