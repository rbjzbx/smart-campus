package io.sxw.services.service;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;

import io.sxw.services.entity.Grade;
import io.sxw.services.mapper.GradeMapper;
import io.sxw.services.vo.GradeListVO;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;


import java.util.ArrayList;
import java.util.List;


@Service
@RequiredArgsConstructor
public class GradeService {
    private final GradeMapper mapper;


    public GradeListVO listByTerm(Long uid, String term){
        List<Grade> list = mapper.selectList(new LambdaQueryWrapper<Grade>()
                .eq(Grade::getUser_id, uid)
                .eq(Grade::getTerm, term));


        List<GradeListVO.Item> items = new ArrayList<>();
        double totalCredit = 0.0, sum = 0.0;
        for(Grade g: list){
            items.add(new GradeListVO.Item(g.getCourse(), g.getCredit(), g.getScore()));
            totalCredit += g.getCredit();
            sum += g.getCredit() * toGPA(g.getScore());
        }
        Double gpa = totalCredit > 0 ? round2(sum / totalCredit) : null;
        return new GradeListVO(term, gpa, items);
    }


    // 简化映射：90-100=>4.0, 80-89=>3.0, 70-79=>2.0, 60-69=>1.0, else 0
    private double toGPA(double score){
        if(score>=90) return 4.0; if(score>=80) return 3.0; if(score>=70) return 2.0; if(score>=60) return 1.0; return 0.0;
    }
    private double round2(double v){ return Math.round(v*100.0)/100.0; }
}