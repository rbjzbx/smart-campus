package io.sxw.admin.service;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import io.sxw.services.entity.Notice;
import io.sxw.services.mapper.NoticeMapper;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;


import java.util.List;


@Service
@RequiredArgsConstructor
public class AdminNoticeService {
    private final NoticeMapper mapper;


    public List<Notice> list(String type){
        return mapper.selectList(new LambdaQueryWrapper<Notice>().eq(type!=null&&!type.isBlank(), Notice::getType, type).orderByDesc(Notice::getId));
    }


    public Long save(Long id, String type, String title, String content){
        Notice n = id==null? new Notice(): mapper.selectById(id);
        n.setType(type); n.setTitle(title); n.setContent(content);
        if(id==null) mapper.insert(n); else mapper.updateById(n);
        return n.getId();
    }


    public void delete(Long id){ mapper.deleteById(id); }
}