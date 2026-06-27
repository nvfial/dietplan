package com.dietplan.service;

import com.dietplan.entity.UserProfile;

/**
 * 用户档案服务
 */
public interface UserProfileService {

    /** 获取用户档案（单用户系统，取第一条） */
    UserProfile getProfile();

    /** 更新用户档案，自动重算TDEE和目标 */
    void updateProfile(UserProfile profile);

    /** 计算TDEE */
    int calcTDEE(UserProfile profile);
}
