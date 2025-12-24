package io.sxw.admin.dto;

import jakarta.validation.constraints.NotBlank;
import lombok.Data;


@Data
public class SysConfigDTO {
    @NotBlank
    private String key;
    @NotBlank
    private String value;
}