package io.sxw.admin.controller;

import io.sxw.admin.dto.UserQueryDTO;
import io.sxw.admin.dto.UserResetPwdDTO;
import io.sxw.admin.service.AdminUserService;
import io.sxw.auth.entity.User;
import io.sxw.common.api.R;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@Tag(name = "用户管理", description = "系统用户管理接口")
@RestController
@RequestMapping("/admin/user")
@RequiredArgsConstructor
public class UserAdminController {
    private final AdminUserService svc;

    @Operation(summary = "查询用户列表", description = "多条件查询用户列表")
    @PostMapping("/list")
    public R<List<User>> list(@RequestBody UserQueryDTO q) {
        return R.ok(svc.list(q.getRole(), q.getCollege(), q.getKeyword()));
    }

    @Operation(summary = "重置用户密码", description = "将指定用户的密码重置为默认密码")
    @PostMapping("/reset-pwd")
    public R<Void> reset(@Valid @RequestBody UserResetPwdDTO dto) {
        svc.resetPwd(dto.getUserId());
        return R.ok(null);
    }

    @Operation(summary = "启用/禁用用户", description = "启用或禁用指定用户账户")
    @PostMapping("/enable")
    public R<Void> enable(@RequestParam Long userId, @RequestParam boolean on) {
        svc.enable(userId, on);
        return R.ok(null);
    }
}