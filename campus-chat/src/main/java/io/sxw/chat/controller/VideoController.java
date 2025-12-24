package io.sxw.chat.controller;

import com.alibaba.cloud.ai.dashscope.spec.DashScopeApiSpec;
import com.alibaba.cloud.ai.dashscope.spec.DashScopeModel;
import com.alibaba.cloud.ai.dashscope.video.DashScopeVideoOptions;
import com.alibaba.cloud.ai.dashscope.video.VideoModel;
import com.alibaba.cloud.ai.dashscope.video.VideoPrompt;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.tags.Tag;
import io.sxw.chat.dto.TextToVideoDTO;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.HashMap;
import java.util.Map;

/**
 * 视频生成控制器
 * 提供文本生成视频、视频特效、首帧生成视频等功能
 *
 * @author yuluo
 * @author <a href="mailto:yuluo08290126@gmail.com">yuluo</a>
 * @see <a href="https://help.aliyun.com/zh/model-studio/image-to-video-api-reference">阿里云视频生成API文档</a>
 */
@Slf4j
@RestController
@RequestMapping("/ai")
@Tag(name = "视频生成", description = "基于阿里云DashScope的视频生成接口")
public class VideoController {

    private final VideoModel videoModel;

    public VideoController(VideoModel videoModel) {
        this.videoModel = videoModel;
    }

    /**
     * 文本生成视频
     */
    @PostMapping("/text-to-video")
    @Operation(summary = "文本生成视频", description = "根据文本描述生成视频")
    public ResponseEntity<Map<String, Object>> textToVideo(@RequestBody TextToVideoDTO dto) {

        try {

            if (dto.getText() == null || dto.getText().trim().isEmpty()) {
                return ResponseEntity.badRequest().body(createErrorResponse("文本内容不能为空"));
            }

            DashScopeVideoOptions options = DashScopeVideoOptions.builder()
                    .model(dto.getModel() != null ? dto.getModel() : DashScopeModel.VideoModel.WANX2_1_T2V_TURBO.getValue())
                    .build();

            String videoUrl = videoModel.call(new VideoPrompt(dto.getText(), options))
                    .getResult()
                    .getOutput()
                    .getVideoUrl();

            log.info("文本生成视频成功，视频URL: {}", videoUrl);

            return ResponseEntity.ok(createSuccessResponse(
                    "文本生成视频成功",
                    Map.of(
                            "videoUrl", videoUrl,
                            "model", options.getModel(),
                            "textLength", dto.getText().length()
                    )
            ));

        } catch (Exception e) {
            log.error("文本生成视频失败", e);
            return ResponseEntity.internalServerError().body(createErrorResponse(
                    "文本生成视频失败: " + e.getMessage()
            ));
        }
    }

    /**
     * 视频特效生成
     */
    @PostMapping("/video-effects")
    @Operation(summary = "视频特效生成", description = "基于图片生成带特效的视频")
    public ResponseEntity<Map<String, Object>> videoEffects(
            @Parameter(description = "图片URL", required = true)
            @RequestParam String imageUrl,

            @Parameter(description = "特效模板", required = true, example = "FLYING")
            @RequestParam String template,

            @Parameter(description = "视频模型", example = "wanx2.1-i2v-turbo")
            @RequestParam(required = false) String model) {

        try {
            log.info("开始视频特效生成，图片URL: {}, 特效: {}, 模型: {}", imageUrl, template, model);

            if (imageUrl == null || imageUrl.trim().isEmpty()) {
                return ResponseEntity.badRequest().body(createErrorResponse("图片URL不能为空"));
            }

            DashScopeVideoOptions options = DashScopeVideoOptions.builder()
                    .model(model != null ? model : DashScopeModel.VideoModel.WANX2_1_I2V_TURBO.getValue())
                    .imageUrl(imageUrl)
                    .template(parseVideoTemplate(template))
                    .build();

            String videoUrl = videoModel.call(new VideoPrompt(options))
                    .getResult()
                    .getOutput()
                    .getVideoUrl();

            log.info("视频特效生成成功，视频URL: {}", videoUrl);

            return ResponseEntity.ok(createSuccessResponse(
                    "视频特效生成成功",
                    Map.of(
                            "videoUrl", videoUrl,
                            "model", options.getModel(),
                            "template", template,
                            "imageUrl", imageUrl
                    )
            ));

        } catch (Exception e) {
            log.error("视频特效生成失败", e);
            return ResponseEntity.internalServerError().body(createErrorResponse(
                    "视频特效生成失败: " + e.getMessage()
            ));
        }
    }

    /**
     * 基于首帧生成视频
     */
    @PostMapping("/first-frame")
    @Operation(summary = "首帧生成视频", description = "基于首帧图片和文本描述生成视频")
    public ResponseEntity<Map<String, Object>> generateFromFirstFrame(
            @Parameter(description = "视频描述文本", required = true)
            @RequestParam String text,

            @Parameter(description = "首帧图片URL", required = true)
            @RequestParam String imageUrl,

            @Parameter(description = "视频模型", example = "wanx2.1-i2v-turbo")
            @RequestParam(required = false) String model) {

        try {
            log.info("开始首帧生成视频，文本: {}, 图片URL: {}, 模型: {}", text, imageUrl, model);

            if (text == null || text.trim().isEmpty()) {
                return ResponseEntity.badRequest().body(createErrorResponse("文本内容不能为空"));
            }
            if (imageUrl == null || imageUrl.trim().isEmpty()) {
                return ResponseEntity.badRequest().body(createErrorResponse("图片URL不能为空"));
            }

            DashScopeVideoOptions options = DashScopeVideoOptions.builder()
                    .model(model != null ? model : DashScopeModel.VideoModel.WANX2_1_I2V_TURBO.getValue())
                    .imageUrl(imageUrl)
                    .build();

            String videoUrl = videoModel.call(new VideoPrompt(text, options))
                    .getResult()
                    .getOutput()
                    .getVideoUrl();

            log.info("首帧生成视频成功，视频URL: {}", videoUrl);

            return ResponseEntity.ok(createSuccessResponse(
                    "首帧生成视频成功",
                    Map.of(
                            "videoUrl", videoUrl,
                            "model", options.getModel(),
                            "textLength", text.length(),
                            "imageUrl", imageUrl
                    )
            ));

        } catch (Exception e) {
            log.error("首帧生成视频失败", e);
            return ResponseEntity.internalServerError().body(createErrorResponse(
                    "首帧生成视频失败: " + e.getMessage()
            ));
        }
    }

    /**
     * 基于首尾帧生成视频
     */
    @PostMapping("/first-last-frame")
    @Operation(summary = "首尾帧生成视频", description = "基于首帧和尾帧图片生成视频")
    public ResponseEntity<Map<String, Object>> generateFromFirstAndLastFrame(
            @Parameter(description = "视频描述文本", required = true)
            @RequestParam String text,

            @Parameter(description = "首帧图片URL", required = true)
            @RequestParam String firstFrameUrl,

            @Parameter(description = "尾帧图片URL", required = true)
            @RequestParam String lastFrameUrl,

            @Parameter(description = "视频模型", example = "wanx2.1-kf2v-plus")
            @RequestParam(required = false) String model) {

        try {
            log.info("开始首尾帧生成视频，文本: {}, 首帧: {}, 尾帧: {}, 模型: {}",
                    text, firstFrameUrl, lastFrameUrl, model);

            if (text == null || text.trim().isEmpty()) {
                return ResponseEntity.badRequest().body(createErrorResponse("文本内容不能为空"));
            }
            if (firstFrameUrl == null || firstFrameUrl.trim().isEmpty()) {
                return ResponseEntity.badRequest().body(createErrorResponse("首帧图片URL不能为空"));
            }
            if (lastFrameUrl == null || lastFrameUrl.trim().isEmpty()) {
                return ResponseEntity.badRequest().body(createErrorResponse("尾帧图片URL不能为空"));
            }

            DashScopeVideoOptions options = DashScopeVideoOptions.builder()
                    .model(model != null ? model : DashScopeModel.VideoModel.WANX2_1_KF2V_PLUS.getValue())
                    .firstFrameUrl(firstFrameUrl)
                    .lastFrameUrl(lastFrameUrl)
                    .build();

            String videoUrl = videoModel.call(new VideoPrompt(text, options))
                    .getResult()
                    .getOutput()
                    .getVideoUrl();

            log.info("首尾帧生成视频成功，视频URL: {}", videoUrl);

            return ResponseEntity.ok(createSuccessResponse(
                    "首尾帧生成视频成功",
                    Map.of(
                            "videoUrl", videoUrl,
                            "model", options.getModel(),
                            "textLength", text.length(),
                            "firstFrameUrl", firstFrameUrl,
                            "lastFrameUrl", lastFrameUrl
                    )
            ));

        } catch (Exception e) {
            log.error("首尾帧生成视频失败", e);
            return ResponseEntity.internalServerError().body(createErrorResponse(
                    "首尾帧生成视频失败: " + e.getMessage()
            ));
        }
    }

    /**
     * 获取支持的视频模型列表
     */
    @GetMapping("/models")
    @Operation(summary = "获取支持的视频模型", description = "获取当前支持的视频生成模型列表")
    public ResponseEntity<Map<String, Object>> getSupportedModels() {
        try {
            Map<String, Object> models = new HashMap<>();

            // 文本生成视频模型
            models.put("textToVideo", Map.of(
                    "wanx2.1-t2v-turbo", "快速生成，性价比高",
                    "wanx2.1-t2v-plus", "高质量生成，细节丰富"
            ));

            // 图片生成视频模型
            models.put("imageToVideo", Map.of(
                    "wanx2.1-i2v-turbo", "基于图片快速生成视频",
                    "wanx2.1-i2v-plus", "基于图片高质量生成视频"
            ));

            // 关键帧生成视频模型
            models.put("keyframeToVideo", Map.of(
                    "wanx2.1-kf2v-plus", "基于首尾帧生成视频"
            ));

            // 视频特效模板
            models.put("videoTemplates", Map.of(
                    "FLYING", "飞行特效",
                    "ZOOM_IN", "放大特效",
                    "ZOOM_OUT", "缩小特效",
                    "PAN_LEFT", "左平移",
                    "PAN_RIGHT", "右平移",
                    "PAN_UP", "上平移",
                    "PAN_DOWN", "下平移"
            ));

            return ResponseEntity.ok(createSuccessResponse("获取模型列表成功", models));

        } catch (Exception e) {
            log.error("获取模型列表失败", e);
            return ResponseEntity.internalServerError().body(createErrorResponse(
                    "获取模型列表失败: " + e.getMessage()
            ));
        }
    }

    /**
     * 健康检查接口
     */
    @GetMapping("/health")
    @Operation(summary = "健康检查", description = "检查视频服务是否正常")
    public ResponseEntity<Map<String, Object>> healthCheck() {
        return ResponseEntity.ok(createSuccessResponse("服务正常", Map.of(
                "service", "video-generation",
                "status", "active",
                "timestamp", System.currentTimeMillis()
        )));
    }

    /**
     * 解析视频特效模板
     */
    private DashScopeApiSpec.VideoTemplate parseVideoTemplate(String template) {
        try {
            return DashScopeApiSpec.VideoTemplate.valueOf(template.toUpperCase());
        } catch (IllegalArgumentException e) {
            log.warn("未知的视频特效模板: {}, 使用默认模板 FLYING", template);
            return DashScopeApiSpec.VideoTemplate.FLYING;
        }
    }

    /**
     * 创建成功响应
     */
    private Map<String, Object> createSuccessResponse(String message, Object data) {
        Map<String, Object> response = new HashMap<>();
        response.put("success", true);
        response.put("message", message);
        response.put("data", data);
        response.put("timestamp", System.currentTimeMillis());
        return response;
    }

    /**
     * 创建错误响应
     */
    private Map<String, Object> createErrorResponse(String error) {
        Map<String, Object> response = new HashMap<>();
        response.put("success", false);
        response.put("error", error);
        response.put("timestamp", System.currentTimeMillis());
        return response;
    }
}