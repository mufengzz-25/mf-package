package io.github.mufengzz.yida.properties;

import lombok.Data;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.stereotype.Component;

@Data
@ConfigurationProperties("mf.yidasync")
@Component
public class DingProperties {
    /**
     * appkey
     */
    private String appKey;

    /**
     * appSecret
     */
    private String appSecret;
    /**
     * 钉钉用户id
     * <p>
     * 填写后，可以快速查询数据，全局只用这一个查询用户
     * </p>
     */
    private String dingUserId;

//    /**
//     * apptoken
//     */
//    private String appType;
//
//    /**
//     * systemToken
//     */
//    private String systemToken;
//
//    /**
//     * formId
//     */
//    private String formid;
    /**
     * accessToken
     * <p>
     * 如果填写了accessToken，则不需要填写appKey和appSecret，且优先使用accessToken
     * </p>
     */
    private String accessToken;

}
