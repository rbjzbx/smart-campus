package io.sxw.services.controller;

import io.sxw.common.api.R;
import io.sxw.services.service.CardService;
import io.sxw.services.vo.CardTxnVO;
import io.sxw.services.vo.CardVO;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@Tag(name = "校园卡", description = "校园卡服务接口")
@RestController
@RequestMapping("/svc/card")
@RequiredArgsConstructor
public class CardController {
    private final CardService svc;

    @Operation(summary = "查询余额", description = "查询当前用户的校园卡余额信息")
    @GetMapping("/balance")
    public R<CardVO> balance(@RequestHeader(value = "X-UID", required = false) Long uid) {
        if (uid == null) uid = 1L;
        return R.ok(svc.balance(uid));
    }

    @Operation(summary = "挂失", description = "挂失当前用户的校园卡")
    @PostMapping("/loss")
    public R<Void> loss(@RequestHeader(value = "X-UID", required = false) Long uid) {
        if (uid == null) uid = 1L;
        svc.setLost(uid, true);
        return R.ok(null);
    }

    @Operation(summary = "解挂", description = "解除当前用户的校园卡挂失状态")
    @PostMapping("/unloss")
    public R<Void> unloss(@RequestHeader(value = "X-UID", required = false) Long uid) {
        if (uid == null) uid = 1L;
        svc.setLost(uid, false);
        return R.ok(null);
    }

    @Operation(summary = "交易记录", description = "查询当前用户的校园卡最近交易记录")
    @GetMapping("/txns")
    public R<List<CardTxnVO>> txns(@RequestHeader(value = "X-UID", required = false) Long uid) {
        if (uid == null) uid = 1L;
        return R.ok(svc.lastTxns(uid, 10));
    }
}