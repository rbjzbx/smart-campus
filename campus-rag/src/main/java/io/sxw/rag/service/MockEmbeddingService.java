package io.sxw.rag.service;

import org.springframework.stereotype.Service;


import java.nio.charset.StandardCharsets;


@Service
public class MockEmbeddingService implements EmbeddingService {
    private static final int D = 128;
    @Override
    public double[] embed(String text) {
        double[] v = new double[D];
        if(text==null) return v;
        String[] toks = text.toLowerCase().replaceAll("[^a-z0-9\u4e00-\u9fa5]"," ").split("\\s+");
        for(String tok: toks){
            if(tok.isEmpty()) continue;
            int h = hash(tok);
            int idx = Math.floorMod(h, D);
            v[idx] += 1.0;
        }
// L2 归一
        double s=0; for(double x:v) s+=x*x; s=Math.sqrt(s);
        if(s>0){ for(int i=0;i<D;i++) v[i]/=s; }
        return v;
    }
    private int hash(String s){
        byte[] b = s.getBytes(StandardCharsets.UTF_8);
        int h=0; for(byte x: b){ h = h*131 + (x&0xff); }
        return h;
    }
}