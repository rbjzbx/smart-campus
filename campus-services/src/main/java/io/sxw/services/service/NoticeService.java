package io.sxw.services.service;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import io.sxw.services.entity.Notice;
import io.sxw.services.mapper.NoticeMapper;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;


import java.util.List;


@Service
@RequiredArgsConstructor
public class NoticeService {
    private final NoticeMapper mapper;
    public List<Notice> listByType(String type){
        return mapper.selectList(new LambdaQueryWrapper<Notice>()
                .eq(type!=null, Notice::getType, type)
                .orderByDesc(Notice::getId));
    }
}