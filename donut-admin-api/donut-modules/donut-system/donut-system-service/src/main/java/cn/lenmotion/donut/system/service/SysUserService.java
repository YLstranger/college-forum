package cn.lenmotion.donut.system.service;

import cn.lenmotion.donut.core.entity.BaseImportResult;
import cn.lenmotion.donut.core.service.DonutService;
import cn.lenmotion.donut.system.entity.po.SysUser;
import cn.lenmotion.donut.system.entity.query.UserQuery;
import cn.lenmotion.donut.system.entity.request.*;
import cn.lenmotion.donut.system.entity.vo.UserResponseVO;
import cn.lenmotion.donut.system.entity.vo.export.UserExportVO;
import com.baomidou.mybatisplus.core.metadata.IPage;

import java.util.List;

public interface SysUserService extends DonutService<SysUser> {

    IPage<UserResponseVO> selectUserPage(UserQuery userQuery);

    List<UserExportVO> selectUserExportList(UserQuery userQuery);

    void exportUserList(UserQuery userQuery);

    SysUser getByUsername(String username);

    Boolean saveOrUpdate(SysUserRequest request);

    UserResponseVO getUserDetail(Long userId);

    BaseImportResult importUser(List<SysUserRequest> userList);

    Boolean updateProfile(UserProfileRequest request);

    Boolean updateAppProfile(Long userId, String nickName, String sex);

    Boolean updateAvatar(UserAvatarRequest request);

    Boolean updatePassword(UserPwdRequest request);

    Boolean resetUserPassword(UserResetPwdRequest request);
}
