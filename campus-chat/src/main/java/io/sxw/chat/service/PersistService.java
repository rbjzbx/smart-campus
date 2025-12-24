package io.sxw.chat.service;

import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;


@Service
@RequiredArgsConstructor
public class PersistService {
//    private final ChatSessionMapper sessionMapper;
//    private final ChatService chatService;
//
//
//    // 每天凌晨3点将最近会话的 Redis 消息落库（演示：扫描全部会话）
//    @Scheduled(cron = "0 0 3 * * ?")
//    public void flushAll(){
//        List<ChatSession> sessions = sessionMapper.selectList(new LambdaQueryWrapper<ChatSession>());
//        for(ChatSession s: sessions){
//            chatService.flushToMysql(s.getId());
//        }
//    }
}