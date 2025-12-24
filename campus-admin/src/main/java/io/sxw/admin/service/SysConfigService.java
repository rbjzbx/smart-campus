package io.sxw.admin.service;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import io.sxw.admin.entity.SysConfig;
import io.sxw.admin.mapper.SysConfigMapper;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;


import java.util.List;


@Service
@RequiredArgsConstructor
public class SysConfigService {
    private final SysConfigMapper mapper;


    public void put(String k, String v){
        SysConfig c = mapper.selectOne(new LambdaQueryWrapper<SysConfig>().eq(SysConfig::getCfg_key, k));
        if(c==null){ c=new SysConfig(); c.setCfg_key(k); c.setCfg_val(v); mapper.insert(c);} else { c.setCfg_val(v); mapper.updateById(c);} }


    public String get(String k){
        SysConfig c = mapper.selectOne(new LambdaQueryWrapper<SysConfig>().eq(SysConfig::getCfg_key, k));
        return c==null? null: c.getCfg_val();
    }


    public List<SysConfig> all(){ return mapper.selectList(new LambdaQueryWrapper<>()); }
}