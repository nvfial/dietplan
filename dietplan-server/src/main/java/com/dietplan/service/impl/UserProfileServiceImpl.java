package com.dietplan.service.impl;

import cn.hutool.core.collection.CollUtil;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.dietplan.algorithm.TDEECalculator;
import com.dietplan.entity.UserProfile;
import com.dietplan.mapper.UserProfileMapper;
import com.dietplan.service.UserProfileService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.util.List;

@Service
@RequiredArgsConstructor
public class UserProfileServiceImpl implements UserProfileService {

    private final UserProfileMapper userProfileMapper;

    @Override
    public UserProfile getProfile() {
        List<UserProfile> list = userProfileMapper.selectList(new LambdaQueryWrapper<>());
        if (CollUtil.isEmpty(list)) {
            // 返回默认值
            UserProfile defaultProfile = new UserProfile();
            defaultProfile.setNickname("默认用户");
            defaultProfile.setHeightCm(new BigDecimal("172"));
            defaultProfile.setWeightKg(new BigDecimal("65"));
            defaultProfile.setAge(25);
            defaultProfile.setGender("MALE");
            defaultProfile.setActivityLevel("LIGHT");
            defaultProfile.setTargetCalories(1750);
            defaultProfile.setTargetProteinG(new BigDecimal("110"));
            defaultProfile.setMaxSodiumMg(2000);
            defaultProfile.setTargetCalDeficit(350);
            defaultProfile.setDinnerModeLocked(1);
            defaultProfile.setDailyTdee(2100);
            userProfileMapper.insert(defaultProfile);
            return defaultProfile;
        }
        return list.get(0);
    }

    @Override
    public void updateProfile(UserProfile profile) {
        // 重新计算TDEE和目标
        int tdee = TDEECalculator.calcFromProfile(profile);
        profile.setDailyTdee(tdee);
        profile.setTargetCalories(tdee - profile.getTargetCalDeficit());
        profile.setTargetProteinG(TDEECalculator.calcTargetProtein(profile));
        profile.setMaxSodiumMg(TDEECalculator.calcMaxSodium());

        UserProfile existing = getProfile();
        if (existing.getId() != null) {
            profile.setId(existing.getId());
            userProfileMapper.updateById(profile);
        } else {
            userProfileMapper.insert(profile);
        }
    }

    @Override
    public int calcTDEE(UserProfile profile) {
        return TDEECalculator.calcFromProfile(profile);
    }
}
