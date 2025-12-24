package io.sxw.admin.service;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import io.sxw.admin.util.Masker;
import io.sxw.auth.entity.User;
import io.sxw.auth.mapper.UserMapper;
import lombok.RequiredArgsConstructor;
import org.mindrot.jbcrypt.BCrypt;
import org.springframework.stereotype.Service;


import java.util.List;
import java.util.stream.Collectors;


@Service
@RequiredArgsConstructor
public class AdminUserService {
    private final UserMapper userMapper;


    public List<User> list(String role, String college, String keyword){
        var q = new LambdaQueryWrapper<User>()
                .eq(role!=null && !role.isBlank(), User::getRole, role)
                .eq(college!=null && !college.isBlank(), User::getCollege, college)
                .and(keyword!=null && !keyword.isBlank(), w -> w
                        .like(User::getUser_no, keyword).or().like(User::getNickname, keyword).or().like(User::getPhone, keyword));
        List<User> raw = userMapper.selectList(q);
        return raw.stream().peek(u -> u.setPhone(Masker.phone(u.getPhone()))).collect(Collectors.toList());
    }


    public void resetPwd(Long userId){
        var u = userMapper.selectById(userId); if(u==null) return;
        u.setPassword(BCrypt.hashpw("Init@123", BCrypt.gensalt()));
        userMapper.updateById(u);
    }


    public void enable(Long userId, boolean on){
        var u = userMapper.selectById(userId); if(u==null) return;
        u.setStatus(on?1:0);
        userMapper.updateById(u);
    }
}