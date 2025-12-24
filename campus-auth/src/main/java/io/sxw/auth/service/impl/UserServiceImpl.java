package io.sxw.auth.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import io.sxw.auth.entity.User;
import io.sxw.auth.mapper.UserMapper;
import io.sxw.auth.service.UserService;
import io.sxw.common.exception.BizException;
import lombok.RequiredArgsConstructor;
import org.mindrot.jbcrypt.BCrypt;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.stereotype.Service;


@Service
@RequiredArgsConstructor
public class UserServiceImpl implements UserService {
    private final UserMapper mapper;
    private final StringRedisTemplate redis;


    @Override
    public User loadByUserNo(String no) {
        return mapper.selectOne(new LambdaQueryWrapper<User>().eq(User::getUser_no, no));
    }


    @Override
    public User loadByPhone(String phone) {
        return mapper.selectOne(new LambdaQueryWrapper<User>().eq(User::getPhone, phone));
    }


    @Override
    public User loadOrCreateByPhone(String phone) {
        User u = loadByPhone(phone);
        if(u!=null) return u;
        u = new User();
        u.setPhone(phone);
        u.setUser_no("S"+System.currentTimeMillis());
        u.setNickname("新用户");
        u.setRole("STUDENT");
        u.setStatus(1);
        u.setPassword(BCrypt.hashpw("Init@123", BCrypt.gensalt()));
        mapper.insert(u);
        return u;
    }


    @Override
    public void bindPhone(Long uid, String phone, String code) {
        String real = redis.opsForValue().get("sms:"+phone);
        if(real==null || !real.equals(code)) throw new BizException("验证码错误");
        User u = mapper.selectById(uid);
        u.setPhone(phone);
        mapper.updateById(u);
    }


    @Override
    public void changePhone(Long uid, String oldPhone, String oldCode, String newPhone, String newCode) {
        String r1=redis.opsForValue().get("sms:"+oldPhone);
        String r2=redis.opsForValue().get("sms:"+newPhone);
        if(r1==null||!r1.equals(oldCode)||r2==null||!r2.equals(newCode)) throw new BizException("验证码错误");
        User u = mapper.selectById(uid);
        if(u.getPhone()==null || !u.getPhone().equals(oldPhone)) throw new BizException("原手机号不匹配");
        u.setPhone(newPhone);
        mapper.updateById(u);
    }


    @Override
    public void updateProfile(Long uid, String nickname, String avatar, String college, String dept) {
        User u = mapper.selectById(uid);
        if(nickname!=null) u.setNickname(nickname);
        if(avatar!=null) u.setAvatar(avatar);
        if(college!=null) u.setCollege(college);
        if(dept!=null) u.setDept(dept);
        mapper.updateById(u);
    }
}