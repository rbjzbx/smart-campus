package io.sxw.services.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.Data;


@Data
public class RepairCreateDTO {
    @NotBlank(message = "类型必填")
    private String type; // WATER_POWER / FURNITURE / NETWORK
    @NotBlank(message = "宿舍号必填")
    private String dorm;
    @NotBlank(message = "描述必填")
    private String descText;
    private String imageUrl; // 可选
}