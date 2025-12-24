package io.sxw.services.service;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;

import io.sxw.services.entity.Timetable;
import io.sxw.services.mapper.TimetableMapper;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;


import java.util.List;


@Service
@RequiredArgsConstructor
public class TimetableService {
    private final TimetableMapper mapper;
    public List<Timetable> byWeek(Long uid, int week){
        return mapper.selectList(new LambdaQueryWrapper<Timetable>()
                .eq(Timetable::getUser_id, uid)
                .eq(Timetable::getWeek, week)
                .orderByAsc(Timetable::getWeekday));
    }
}