package io.sxw.admin.service;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import io.sxw.rag.entity.RagChunk;
import io.sxw.rag.entity.RagDoc;
import io.sxw.rag.mapper.RagChunkMapper;
import io.sxw.rag.mapper.RagDocMapper;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;


import java.util.List;


@Service
@RequiredArgsConstructor
public class AdminRagService {
    private final RagDocMapper docMapper;
    private final RagChunkMapper chunkMapper;


    public List<RagDoc> docs(){ return docMapper.selectList(new LambdaQueryWrapper<RagDoc>().orderByDesc(RagDoc::getId)); }
    public void deleteDoc(Long id){
        chunkMapper.delete(new LambdaQueryWrapper<RagChunk>().eq(RagChunk::getDoc_id, id));
        docMapper.deleteById(id);
    }
}