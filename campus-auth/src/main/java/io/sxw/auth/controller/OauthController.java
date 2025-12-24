package io.sxw.auth.controller;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import io.sxw.auth.entity.SocialAccount;
import io.sxw.auth.entity.User;
import io.sxw.auth.mapper.SocialAccountMapper;
import io.sxw.auth.mapper.UserMapper;
import io.sxw.auth.security.JwtUtil;
import io.sxw.common.api.R;
import io.sxw.common.until.Ids;
import io.sxw.common.vo.TokenVO;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

import java.time.Duration;

@Tag(name = "第三方登录", description = "钉钉/飞书等第三方OAuth登录接口")
@RestController
@RequestMapping("/oauth")
@RequiredArgsConstructor
public class OauthController {
    private final SocialAccountMapper socialMapper;
    private final UserMapper userMapper;
    private final JwtUtil jwtUtil;

    @Operation(summary = "第三方OAuth登录", description = "通过第三方平台的openId进行登录")
    @PostMapping("/login")
    public R<TokenVO> login(@RequestParam String provider, @RequestParam String openId) {
        SocialAccount sa = socialMapper.selectOne(new LambdaQueryWrapper<SocialAccount>()
                .eq(SocialAccount::getProvider, provider).eq(SocialAccount::getOpen_id, openId));
        User u;
        if (sa == null) {
            // 未绑定：创建新用户并绑定（也可返回 409 让前端走绑定流程）
            u = new User();
            u.setUser_no("S" + System.currentTimeMillis());
            u.setNickname(provider + "用户");
            u.setRole("STUDENT");
            u.setStatus(1);
            userMapper.insert(u);

            sa = new SocialAccount();
            sa.setUser_id(u.getId());
            sa.setProvider(provider);
            sa.setOpen_id(openId);
            socialMapper.insert(sa);
        } else {
            u = userMapper.selectById(sa.getUser_id());
        }
        String token = jwtUtil.createToken(u.getId());
        return R.ok(TokenVO.of(token));
    }

    @Operation(summary = "绑定第三方账号", description = "将当前登录用户与第三方平台账号进行绑定")
    @PostMapping("/bind")
    public R<Void> bind(@RequestAttribute Long userId,
                        @RequestParam String provider, @RequestParam String openId) {
        SocialAccount exist = socialMapper.selectOne(new LambdaQueryWrapper<SocialAccount>()
                .eq(SocialAccount::getProvider, provider).eq(SocialAccount::getOpen_id, openId));
        if (exist == null) {
            SocialAccount sa = new SocialAccount();
            sa.setUser_id(userId);
            sa.setProvider(provider);
            sa.setOpen_id(openId);
            socialMapper.insert(sa);
        }
        return R.ok(null);
    }

    @Operation(summary = "解绑第三方账号", description = "解除当前用户与第三方平台账号的绑定关系")
    @PostMapping("/unbind")
    public R<Void> unbind(@RequestAttribute Long userId,
                          @RequestParam String provider) {
        socialMapper.delete(new LambdaQueryWrapper<SocialAccount>()
                .eq(SocialAccount::getUser_id, userId).eq(SocialAccount::getProvider, provider));
        return R.ok(null);
    }
}