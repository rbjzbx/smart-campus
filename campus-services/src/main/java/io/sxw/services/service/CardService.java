package io.sxw.services.service;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import io.sxw.services.entity.Card;
import io.sxw.services.entity.CardTxn;
import io.sxw.services.mapper.CardMapper;
import io.sxw.services.mapper.CardTxnMapper;
import io.sxw.services.vo.CardTxnVO;
import io.sxw.services.vo.CardVO;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;


import java.util.List;
import java.util.stream.Collectors;


@Service
@RequiredArgsConstructor
public class CardService {
    private final CardMapper cardMapper;
    private final CardTxnMapper txnMapper;


    public CardVO balance(Long uid){
        Card c = cardMapper.selectOne(new LambdaQueryWrapper<Card>().eq(Card::getUser_id, uid));
        if(c==null){ c=new Card(); c.setUser_id(uid); c.setBalance(0.0); c.setLost(0); cardMapper.insert(c); }
        return new CardVO(c.getBalance(), c.getLost());
    }


    public void setLost(Long uid, boolean lost){
        Card c = cardMapper.selectOne(new LambdaQueryWrapper<Card>().eq(Card::getUser_id, uid));
        if(c!=null){ c.setLost(lost?1:0); cardMapper.updateById(c);} }


    public List<CardTxnVO> lastTxns(Long uid, int n){
        List<CardTxn> list = txnMapper.selectList(new LambdaQueryWrapper<CardTxn>()
                .eq(CardTxn::getUser_id, uid).orderByDesc(CardTxn::getId).last("limit "+n));
        return list.stream().map(t-> new CardTxnVO(t.getType(), t.getAmount(), t.getCreated_at())).collect(Collectors.toList());
    }
}