package io.sxw.services.controller;

import io.sxw.common.api.R;
import io.sxw.services.service.GradeService;
import io.sxw.services.vo.GradeListVO;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

@Tag(name = "成绩查询", description = "学生成绩查询接口")
@RestController
@RequestMapping("/svc/grade")
@RequiredArgsConstructor
public class GradeController {
    private final GradeService svc;

    @Operation(summary = "查询学期成绩", description = "查询指定学期的学生成绩列表")
    @GetMapping("/list")
    public R<GradeListVO> list(@RequestHeader(value = "X-UID", required = false) Long uid,
                               @RequestParam String term) {
        if (uid == null) uid = 1L;
        return R.ok(svc.listByTerm(uid, term));
    }
}