package io.sxw.admin.config;

import io.sxw.admin.entity.AdminOpLog;
import io.sxw.admin.mapper.AdminOpLogMapper;
import jakarta.servlet.http.HttpServletRequest;
import lombok.RequiredArgsConstructor;
import org.aspectj.lang.JoinPoint;
import org.aspectj.lang.annotation.AfterReturning;
import org.aspectj.lang.annotation.Aspect;
import org.aspectj.lang.annotation.Pointcut;
import org.springframework.stereotype.Component;


@Component
@Aspect
@RequiredArgsConstructor
public class AdminLogAspect {
    private final AdminOpLogMapper logMapper;
    private final HttpServletRequest req;


    @Pointcut("execution(* io.sxw.admin.controller..*(..))")
    public void adminApi(){ }


    @AfterReturning("adminApi()")
    public void after(JoinPoint jp){
        try{
            AdminOpLog l = new AdminOpLog();
            l.setOperator("admin"); // Demo：生产中取登录身份
            l.setAction(jp.getSignature().toShortString());
            l.setIp(req.getRemoteAddr());
            logMapper.insert(l);
        }catch(Exception ignore){}
    }
}
