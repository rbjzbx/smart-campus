package io.sxw.services.service;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import io.sxw.services.entity.Repair;
import io.sxw.services.mapper.RepairMapper;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;


import java.util.List;


@Service
@RequiredArgsConstructor
public class RepairService {
    private final RepairMapper mapper;


    public Long create(Long uid, String type, String dorm, String desc, String imageUrl){
        Repair r = new Repair();
        r.setUser_id(uid);
        r.setType(type);
        r.setDorm(dorm);
        r.setDesc_text(desc);
        r.setImage_url(imageUrl);
        r.setStatus("PENDING");
        mapper.insert(r);
        return r.getId();
    }


    public List<Repair> list(Long uid){
        return mapper.selectList(new LambdaQueryWrapper<Repair>()
                .eq(Repair::getUser_id, uid)
                .orderByDesc(Repair::getId));
    }


    public Repair get(Long id){ return mapper.selectById(id); }


    public void progress(Long id, String status){
        Repair r = mapper.selectById(id);
        if(r!=null){ r.setStatus(status); mapper.updateById(r); }
    }
}