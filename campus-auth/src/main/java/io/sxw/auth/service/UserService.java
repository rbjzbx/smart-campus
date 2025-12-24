package io.sxw.auth.service;


import io.sxw.auth.entity.User;

public interface UserService {
    User loadByUserNo(String no);
    User loadByPhone(String phone);
    User loadOrCreateByPhone(String phone);
    void bindPhone(Long uid, String phone, String code);
    void changePhone(Long uid, String oldPhone, String oldCode, String newPhone, String newCode);
    void updateProfile(Long uid, String nickname, String avatar, String college, String dept);
}
