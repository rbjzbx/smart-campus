package io.sxw.rag.service;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import io.sxw.rag.entity.RagChunk;
import io.sxw.rag.entity.RagDoc;
import io.sxw.rag.mapper.RagChunkMapper;
import io.sxw.rag.mapper.RagDocMapper;
import io.sxw.rag.vo.AnswerVO;
import io.sxw.rag.vo.SourceVO;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;


import java.util.*;


@Service
@RequiredArgsConstructor
public class RagService {
    private final RagDocMapper docMapper;
    private final RagChunkMapper chunkMapper;
    private final Chunker chunker;
    private final EmbeddingService embedding;


    public Long createDoc(String title, String text, String url, String tags){
        RagDoc d = new RagDoc(); d.setTitle(title); d.setSource_url(url); d.setTags(tags);
        docMapper.insert(d);
        if(text!=null && !text.isBlank()){
            var parts = chunker.split(text);
            int ord=0;
            for(String p: parts){
                RagChunk c = new RagChunk();
                c.setDoc_id(d.getId());
                c.setOrd(ord++);
                c.setContent(p);
                c.setVector_json(toJson(embedding.embed(p)));
                chunkMapper.insert(c);
            }
        }
        return d.getId();
    }
    public List<RagDoc> listDoc(){
        return docMapper.selectList(new LambdaQueryWrapper<RagDoc>().orderByDesc(RagDoc::getId));
    }


    public void deleteDoc(Long id){
        chunkMapper.delete(new LambdaQueryWrapper<RagChunk>().eq(RagChunk::getDoc_id, id));
        docMapper.deleteById(id);
    }


    public AnswerVO query(String q, int topK, String filterTag){
        double[] qv = embedding.embed(q);
        List<RagChunk> chunks = chunkMapper.selectList(new LambdaQueryWrapper<RagChunk>());
// 可选：按标签过滤（需要先映射 doc->tags）
        if(filterTag!=null && !filterTag.isBlank()){
            var docs = docMapper.selectList(new LambdaQueryWrapper<RagDoc>().like(RagDoc::getTags, filterTag));
            Set<Long> allowed = new HashSet<>(); for(RagDoc d: docs) allowed.add(d.getId());
            chunks.removeIf(c -> !allowed.contains(c.getDoc_id()));
        }


// 计算相似度
        PriorityQueue<Map.Entry<RagChunk,Double>> pq = new PriorityQueue<>(Comparator.comparingDouble(Map.Entry::getValue));
        for(RagChunk c: chunks){
            double s = cosine(qv, fromJson(c.getVector_json()));
            pq.offer(new AbstractMap.SimpleEntry<>(c, s));
            if(pq.size()>Math.max(1, topK)) pq.poll();
        }
        List<Map.Entry<RagChunk,Double>> best = new ArrayList<>();
        while(!pq.isEmpty()) best.add(pq.poll());
        Collections.reverse(best);


// 组装溯源
        Map<Long,RagDoc> docCache = new HashMap<>();
        List<SourceVO> src = new ArrayList<>();
        StringBuilder ctx = new StringBuilder();
        for(var e: best){
            RagChunk c = e.getKey();
            RagDoc d = docCache.computeIfAbsent(c.getDoc_id(), id-> docMapper.selectById(id));
            src.add(new SourceVO(c.getDoc_id(), d==null?"#":d.getTitle(), c.getOrd(), snippet(c.getContent())));
            ctx.append("[片段] ").append(c.getContent()).append("\n");
        }
        String answer = generateAnswer(ctx.toString(), q);
        return new AnswerVO(answer, src);
    }
    private String snippet(String s){ return (s==null)?"": (s.length()>60? s.substring(0,60)+"…": s); }


    private static String toJson(double[] v){
        StringBuilder sb = new StringBuilder("[");
        for(int i=0;i<v.length;i++){ if(i>0) sb.append(','); sb.append(String.format(java.util.Locale.US, "%.6f", v[i])); }
        return sb.append(']').toString();
    }
    private static double[] fromJson(String j){
        if(j==null||j.isBlank()) return new double[128];
        String t = j.replace("["," ").replace("]"," ").trim();
        String[] p = t.split(",");
        double[] v = new double[p.length];
        for(int i=0;i<p.length;i++){ try{ v[i]=Double.parseDouble(p[i]); }catch(Exception ignore){} }
        return v;
    }
    private static double cosine(double[] a, double[] b){
        int n = Math.min(a.length, b.length); double ab=0, aa=0, bb=0; for(int i=0;i<n;i++){ ab+=a[i]*b[i]; aa+=a[i]*a[i]; bb+=b[i]*b[i]; }
        if(aa==0||bb==0) return 0; return ab/Math.sqrt(aa*bb);
    }
    private String generateAnswer(String context, String q){
// 演示版：将片段拼接成“基于知识库的回答”
        if(context.isBlank()) return "未检索到相关知识，请补充资料或放宽条件。";
        return "基于已收录资料，为你的问题『"+q+"』给出要点概述：\n"+
                "- 关键依据来自以下片段，已在“知识来源”列出；\n"+
                "- 若需更准确的答复，可继续上传更完整的文档。";
    }
}