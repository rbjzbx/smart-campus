package io.sxw.mcp.mcp;

import java.util.Map;


public interface McpService {
    /** 服务名（唯一） */
    String name();
    /**
     * 统一调用入口
     * @param params 入参（Map）
     * @return 结果（Map）
     */
    Map<String,Object> call(Map<String,Object> params);
}