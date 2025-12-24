package io.sxw.rag.service;

import org.springframework.stereotype.Component;


import java.util.ArrayList;
import java.util.List;


@Component
public class Chunker {
    /**
     * 将文本按 100-200 字附近、优先在标点处分段
     */
    public List<String> split(String text){
        List<String> out = new ArrayList<>();
        if(text==null || text.isBlank()) return out;
        String t = text.trim();
        int n = t.length();
        int i = 0; int target = 160; // 中位数
        while(i < n){
            int end = Math.min(n, i + target);
// 向右寻找最近的句末标点
            int j = end;
            while(j < n && j < i + 220 && !isBreak(t.charAt(j))) j++;
            if(j < n && isBreak(t.charAt(j))) end = j+1;
// 向左兜底
            if(end - i < 80){
                int k = end; while(k>i && !isBreak(t.charAt(k-1))) k--; if(k>i) end = k;
            }
            out.add(t.substring(i, end).trim());
            i = end;
        }
        return out;
    }
    private boolean isBreak(char c){ return c=='。' || c=='！' || c=='？' || c=='.' || c=='!' || c=='?'; }
}