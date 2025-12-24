package io.sxw.auth.controller;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import io.sxw.auth.entity.User;
import io.sxw.auth.mapper.UserMapper;
import io.sxw.auth.service.UserService;
import io.sxw.common.api.R;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

@Tag(name = "个人中心", description = "个人资料管理接口")
@RestController
@RequestMapping("/profile")
@RequiredArgsConstructor
public class ProfileController {
    private final UserMapper userMapper;
    private final UserService userService;

    @Operation(summary = "获取个人资料", description = "获取当前登录用户的完整个人资料信息")
    @GetMapping("/me")
    public R<User> me(@RequestAttribute Long userId) {
        return R.ok(userMapper.selectById(userId));
    }

    @Operation(summary = "更新个人资料", description = "更新当前登录用户的个人资料")
    @PostMapping("/update")
    public R<Void> update(@RequestAttribute Long userId,
                          @RequestParam(required = false) String nickname,
                          @RequestParam(required = false) String avatar,
                          @RequestParam(required = false) String college,
                          @RequestParam(required = false) String dept) {
        userService.updateProfile(userId, nickname, avatar, college, dept);
        return R.ok(null);
    }
}