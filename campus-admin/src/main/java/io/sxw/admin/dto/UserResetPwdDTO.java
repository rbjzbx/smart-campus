package io.sxw.admin.dto;

import jakarta.validation.constraints.NotNull;
import lombok.Data;


@Data
public class UserResetPwdDTO {
    @NotNull
    private Long userId;
}
