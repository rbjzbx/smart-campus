package io.sxw.common.dto;

import io.sxw.common.validation.Password;
import jakarta.validation.constraints.NotBlank;
import lombok.Data;

@Data
public class PassLoginDTO {
    @NotBlank(message = "账号不可为空")
    private String userNo;

    @Password
    private String password;
}
