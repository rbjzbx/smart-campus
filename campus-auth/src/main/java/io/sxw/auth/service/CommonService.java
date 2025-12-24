package io.sxw.auth.service;


import com.aliyun.oss.OSSClient;
import com.aliyun.oss.model.ObjectMetadata;
import com.aliyuncs.exceptions.ServerException;
import com.cloopen.rest.sdk.BodyType;
import com.cloopen.rest.sdk.CCPRestSmsSDK;
import io.sxw.auth.config.CloopenConfig;
import io.sxw.auth.vo.FileUrlVO;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;


import java.io.IOException;
import java.io.InputStream;
import java.text.SimpleDateFormat;
import java.time.Duration;
import java.util.*;
import java.util.concurrent.ThreadLocalRandom;


@Service
@Slf4j
@RequiredArgsConstructor
public class CommonService {
    private final OSSClient ossClient;
    private final StringRedisTemplate redis;
    private final CloopenConfig cloopenConfig;
    @Value("${aliyun.oss.bucketName}")
    private String bucketName;
    public void send(String phone){
        if(redis.opsForValue().get("sms:"+phone+":cd")!=null) throw new RuntimeException("请稍后再试");
        int code = ThreadLocalRandom.current().nextInt(1000, 9999);
        redis.opsForValue().set("sms:"+phone, String.valueOf(code), Duration.ofMinutes(5));
        redis.opsForValue().set("sms:"+phone+":cd","1", Duration.ofSeconds(60));
        log.info("[SMS] {} -> {}", phone, code); // 替代真实短信通道
//         调⽤内部⽅法发送短信
//        boolean result = cloopenSendSms(phone, code);
//        if (result) {
//            log.info(" ============= 短信发送成功 ============= ");
//        }
    }


    public boolean verify(String phone, String code){
        String real = redis.opsForValue().get("sms:"+phone);
        return real!=null && real.equals(code);
    }
    /**
     * cloopen 发送短信
     *
     * @param phone 电话
     * @param code 验证码
     * @return boolean
     */
    private boolean cloopenSendSms(String phone, int code) {
        try {
            log.info(" ============= 创建短信发送通道中 ============= \nphone is {},code is {}", phone, code);
            String serverIp = cloopenConfig.getServerIp();
            // 请求端⼝
            String serverPort = cloopenConfig.getPort();
            // 主账号,登陆云通讯⽹站后,可在控制台⾸⻚看到开发者主账号ACCOUNT SID和主账号令牌AUTH TOKEN
            String accountSId = cloopenConfig.getAccountSId();
            String accountToken = cloopenConfig.getAccountToken();
            // 请使⽤管理控制台中已创建应⽤的APPID
            String appId = cloopenConfig.getAppId();
            CCPRestSmsSDK sdk = new CCPRestSmsSDK();
            sdk.init(serverIp, serverPort);
            sdk.setAccount(accountSId, accountToken);
            sdk.setAppId(appId);
            sdk.setBodyType(BodyType.Type_JSON);
            String templateId = cloopenConfig.getTemplateId();
            String[] datas = {String.valueOf(code), "1"};
            HashMap<String, Object> result = sdk.sendTemplateSMS(phone, templateId, datas, "1234", UUID.randomUUID().toString());
            if ("000000".equals(result.get("statusCode"))) {
                // 正常返回输出data包体信息（map）
                HashMap<String, Object> data = (HashMap<String, Object>) result.get("data");
                Set<String> keySet = data.keySet();
                for (String key : keySet) {
                    Object object = data.get(key);
                    log.info("{} = {}", key, object);
                }
            } else {
                // 异常返回输出错误码和错误信息
                log.error("错误码={} 错误信息= {}", result.get("statusCode"), result.get("statusMsg"));
            }
        } catch (Exception e) {

        }
        return true;
    }

    //上传图片
    public FileUrlVO upload(MultipartFile uploadFile) throws ServerException {
        // 1. 原始文件名
        String originalFilename = uploadFile.getOriginalFilename();
        String fileType = originalFilename.substring(originalFilename.lastIndexOf("."));

        // 2. 新文件名
        String newFileName = UUID.randomUUID().toString() + fileType;

        // 3. 日期路径
        String filePath = new SimpleDateFormat("yyyy/MM/dd").format(new Date());
        String ossKey = filePath + "/" + newFileName;

        // 4. 自动识别 MIME 类型（Tika 或 Spring 自带）
        String contentType = Optional.ofNullable(uploadFile.getContentType())
                .orElse("application/octet-stream");

        // 5. 元数据
        ObjectMetadata meta = new ObjectMetadata();
        meta.setContentType(contentType);

        // 6. 上传
        try (InputStream in = uploadFile.getInputStream()) {
            ossClient.putObject(bucketName, ossKey, in, meta);
        } catch (IOException e) {
            throw new ServerException("文件上传失败",e.toString());
        }

        // 7. 返回访问地址
        String url = "https://" + bucketName + "." + ossClient.getEndpoint().getHost() + "/" + ossKey;
        return new FileUrlVO(url);
    }
}