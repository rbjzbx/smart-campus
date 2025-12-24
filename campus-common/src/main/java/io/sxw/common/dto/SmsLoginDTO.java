package io.sxw.common.dto;

import jakarta.validation.constraints.NotBlank;
import lombok.Data;

@Data
public class SmsLoginDTO {
    @NotBlank(message = "手机号不可为空")
    private String phone;

    @NotBlank(message = "验证码不可为空")
    private String code;
}