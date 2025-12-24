package io.sxw.common.vo;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class TokenVO {
    private String token;

    public static TokenVO of(String token) {
        return new TokenVO(token);
    }
}