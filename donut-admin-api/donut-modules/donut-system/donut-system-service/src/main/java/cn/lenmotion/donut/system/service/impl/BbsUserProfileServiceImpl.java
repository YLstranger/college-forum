package cn.lenmotion.donut.system.service.impl;

import cn.hutool.core.util.StrUtil;
import cn.lenmotion.donut.core.service.impl.DonutServiceImpl;
import cn.lenmotion.donut.core.utils.AssertUtils;
import cn.lenmotion.donut.system.entity.po.BbsUserProfile;
import cn.lenmotion.donut.system.entity.po.SysUser;
import cn.lenmotion.donut.system.mapper.BbsUserProfileMapper;
import cn.lenmotion.donut.system.service.BbsUserProfileService;
import cn.lenmotion.donut.system.service.SysUserService;
import com.baomidou.mybatisplus.core.toolkit.Wrappers;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
public class BbsUserProfileServiceImpl extends DonutServiceImpl<BbsUserProfileMapper, BbsUserProfile> implements BbsUserProfileService {

    private final SysUserService sysUserService;

    @Override
    @Transactional(rollbackFor = Exception.class)
    public Boolean updateBio(Long userId, String bio) {
        SysUser user = sysUserService.getById(userId);
        AssertUtils.notNull(user, "用户不存在");

        String normalizedBio = StrUtil.maxLength(StrUtil.trimToEmpty(bio), 100);
        BbsUserProfile profile = this.getOne(Wrappers.<BbsUserProfile>lambdaQuery()
                .eq(BbsUserProfile::getUserId, userId)
                .eq(BbsUserProfile::getDeleted, 0)
                .last(" limit 1 "));

        if (profile == null) {
            profile = new BbsUserProfile();
            profile.setUserId(userId);
            profile.setBio(normalizedBio);
            profile.setStatus(1);
            profile.setPostCount(0);
            profile.setLikeCount(0);
            profile.setFansCount(0);
            profile.setFollowCount(0);
            profile.setDeleted(0);
            this.save(profile);
        } else {
            profile.setBio(normalizedBio);
            this.updateById(profile);
        }

        SysUser updateUser = new SysUser();
        updateUser.setId(userId);
        updateUser.setRemark(normalizedBio);
        sysUserService.updateById(updateUser);
        return true;
    }
}
