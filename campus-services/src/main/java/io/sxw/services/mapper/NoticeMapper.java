package io.sxw.services.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import io.sxw.services.entity.Notice;
import org.apache.ibatis.annotations.Mapper;

@Mapper
public interface NoticeMapper extends BaseMapper<Notice> {}