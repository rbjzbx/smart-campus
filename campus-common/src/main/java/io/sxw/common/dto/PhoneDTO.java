package io.sxw.common.dto;

import jakarta.validation.constraints.NotBlank;
import lombok.Data;

@Data
public class PhoneDTO {
    @NotBlank(message = "手机号不可为空")
    private String phone;
}