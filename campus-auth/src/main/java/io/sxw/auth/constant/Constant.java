package io.sxw.auth.constant;

public interface Constant {
    // 用户id
    String USER_ID = "userId";

    // Token黑名单相关常量
    String TOKEN_BLACKLIST = "token:blacklist";
    // Redis中Token黑名单过期时间（秒）
    long TOKEN_BLACKLIST_EXPIRE_TIME = 48 * 60 * 60;
}
