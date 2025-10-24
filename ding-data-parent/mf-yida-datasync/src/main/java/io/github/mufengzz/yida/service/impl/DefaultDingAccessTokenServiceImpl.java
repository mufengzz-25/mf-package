package io.github.mufengzz.yida.service.impl;

import cn.hutool.core.date.DateTime;
import cn.hutool.core.date.DateUtil;
import cn.hutool.core.util.StrUtil;
import com.aliyun.dingtalkoauth2_1_0.Client;
import com.aliyun.dingtalkoauth2_1_0.models.GetAccessTokenResponse;
import com.aliyun.dingtalkoauth2_1_0.models.GetAccessTokenResponseBody;
import io.github.mufengzz.yida.properties.DingProperties;
import io.github.mufengzz.yida.service.DingAccessTokenService;
import io.github.mufengzz.yida.service.DingClientService;
import lombok.Data;
import lombok.extern.slf4j.Slf4j;

import javax.annotation.Resource;
import java.util.Date;
@Slf4j
public class DefaultDingAccessTokenServiceImpl implements DingAccessTokenService {
    private TokenData tokenData;
    @Resource
    private DingClientService dingClientService;
    @Resource
    private DingProperties dingProperties;

    /**
     * 获取token
     *
     * @return 钉钉访问令牌
     */
    public String getDingAccessToken() {
        if (StrUtil.isNotBlank(dingProperties.getAccessToken())) {
            return dingProperties.getAccessToken();
        }

        if (tokenData == null) {
            tokenData = new TokenData();
            tokenData.setToken("1");
            tokenData.setDate(new Date(1));
        }

        DateTime dateTime = DateUtil.offsetMinute(new Date(), -115);
        if (tokenData.getDate().compareTo(dateTime) < 0) {
            Client client = dingClientService.auth2Client();
            com.aliyun.dingtalkoauth2_1_0.models.GetAccessTokenRequest getAccessTokenRequest = new com.aliyun.dingtalkoauth2_1_0.models.GetAccessTokenRequest()
                    .setAppKey(dingProperties.getAppKey())
                    .setAppSecret(dingProperties.getAppSecret());
            try {
                GetAccessTokenResponse accessToken = client.getAccessToken(getAccessTokenRequest);
                GetAccessTokenResponseBody body = accessToken.getBody();
                String accessToken1 = body.accessToken;
                tokenData = new TokenData();
                tokenData.setToken(accessToken1);
                tokenData.setDate(new Date());
//            System.out.println(accessToken1);
            } catch (Exception err) {
                log.info("token拿取失败");
                throw new RuntimeException(err);
            }
        }
        log.info("token拿取成功");
        return tokenData.getToken();

    }

    @Data
    public static class TokenData {
        private String token;
        private Date date;
    }
}
