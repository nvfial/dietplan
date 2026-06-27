package com.dietplan.controller;

import com.dietplan.dto.R;
import com.dietplan.entity.UserProfile;
import com.dietplan.service.UserProfileService;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

/**
 * 用户档案控制器
 */
@RestController
@RequestMapping("/profile")
@RequiredArgsConstructor
public class UserProfileController {

    private final UserProfileService userProfileService;

    /** 获取用户档案 */
    @GetMapping
    public R<UserProfile> getProfile() {
        return R.ok(userProfileService.getProfile());
    }

    /** 更新用户档案（自动重算TDEE和目标） */
    @PutMapping
    public R<Void> updateProfile(@RequestBody UserProfile profile) {
        userProfileService.updateProfile(profile);
        return R.ok();
    }

    /** 仅计算TDEE预览（不保存） */
    @PostMapping("/calc-tdee")
    public R<Integer> calcTDEE(@RequestBody UserProfile profile) {
        return R.ok(userProfileService.calcTDEE(profile));
    }
}
