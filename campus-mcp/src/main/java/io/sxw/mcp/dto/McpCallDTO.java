package io.sxw.mcp.dto;

import jakarta.validation.constraints.NotBlank;
import lombok.Data;


import java.util.Map;


@Data
public class McpCallDTO {
    @NotBlank(message = "name 不能为空")
    private String name; // 服务名：weather / translate / express
    private Map<String,Object> params; // 参数
}