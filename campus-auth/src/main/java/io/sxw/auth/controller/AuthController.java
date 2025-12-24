package io.sxw.auth.controller;

import com.aliyuncs.exceptions.ServerException;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import io.sxw.auth.entity.User;
import io.sxw.auth.security.JwtUtil;
import io.sxw.auth.service.CommonService;
import io.sxw.auth.service.UserService;
import io.sxw.auth.vo.FileUrlVO;
import io.sxw.common.api.R;
import io.sxw.common.dto.*;
import io.sxw.common.until.Ids;
import io.sxw.common.vo.TokenVO;
import io.sxw.starter.common.result.Result;
import jakarta.servlet.http.HttpServletRequest;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.mindrot.jbcrypt.BCrypt;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.time.Duration;
@Slf4j
@Tag(name = "认证授权", description = "用户认证与授权管理接口")
@RestController
@RequestMapping("/auth")
@RequiredArgsConstructor
public class AuthController {
    private final UserService userService;
    private final CommonService commonService;
    private final JwtUtil jwtUtil;
    private final HttpServletRequest request;

    @Operation(summary = "账号密码登录", description = "使用学号/工号和密码进行系统登录")
    @PostMapping("/password/login")
    public R<TokenVO> passLogin(@RequestBody PassLoginDTO dto) {
        User u = userService.loadByUserNo(dto.getUserNo());
        if (u == null || u.getStatus() != 1 || !BCrypt.checkpw(dto.getPassword(), u.getPassword())) {
            return R.fail("账号或密码错误");
        }
        String token = jwtUtil.createToken(u.getId());
        log.info("================"+u.getId().toString());
        return R.ok(TokenVO.of(token));
    }

    @Operation(summary = "发送短信验证码", description = "向指定手机号发送验证码")
    @PostMapping("/sms/send")
    public R<Void> smsSend(@RequestBody PhoneDTO dto) {
        commonService.send(dto.getPhone());
        return R.ok(null);
    }
    @PostMapping(value = "/upload/file")
    @ResponseBody
    @Operation(summary = "文件上传")
    public R<FileUrlVO> upload(@RequestBody MultipartFile file) throws ServerException {
        return R.ok(commonService.upload(file));
    }
    @Operation(summary = "短信登录", description = "使用手机号和短信验证码进行登录")
    @PostMapping("/sms/login")
    public R<TokenVO> smsLogin(@RequestBody SmsLoginDTO dto) {
        if (!commonService.verify(dto.getPhone(), dto.getCode())) return R.fail("验证码错误");
        User u = userService.loadOrCreateByPhone(dto.getPhone());
        String token = jwtUtil.createToken(u.getId());
        return R.ok(TokenVO.of(token));
    }

    @Operation(summary = "绑定手机号", description = "为当前登录用户绑定手机号")
    @PostMapping("/bind/phone")
    public R<Void> bindPhone(@RequestAttribute Long userId,
                             @RequestBody PhoneBindDTO dto) {
        userService.bindPhone(userId, dto.getPhone(), dto.getVerifyCode());
        return R.ok(null);
    }

    /**
     * 用户登出接口
     * @return 统一响应结果
     */
    @PostMapping("/logout")
    @Operation(
            summary = "用户登出",
            description = "用户登出，将当前Token加入黑名单使其失效"
    )
    public Result<Void> logout() {
        try {
            // 从请求头获取Token
            String token = request.getHeader("Authorization");

            if (token != null && !token.isEmpty()) {
                // 去掉Bearer前缀
                if (token.startsWith("Bearer ")) {
                    token = token.substring(7);
                }
                // 将Token加入黑名单
                jwtUtil.addToBlacklist(token);
                return Result.success();
            }

            return Result.error("无效的Token");
        } catch (Exception e) {
            return Result.error("登出失败：" + e.getMessage());
        }
    }
}