package io.sxw.services.controller;

import io.sxw.common.api.R;
import io.sxw.services.entity.Timetable;
import io.sxw.services.service.TimetableService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@Tag(name = "课程表", description = "学生课程表查询接口")
@RestController
@RequestMapping("/svc/timetable")
@RequiredArgsConstructor
public class TimetableController {
    private final TimetableService svc;

    @Operation(summary = "查询周课表", description = "查询指定周数的课程表")
    @GetMapping("/week/{week}")
    public R<List<Timetable>> byWeek(@RequestHeader(value = "X-UID", required = false) Long uid,
                                     @PathVariable int week) {
        if (uid == null) uid = 1L;
        return R.ok(svc.byWeek(uid, week));
    }
}