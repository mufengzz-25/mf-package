package top.mf.ding.uitl;

import com.aliyun.dingtalkoauth2_1_0.models.GetAccessTokenResponse;
import com.aliyun.dingtalkoauth2_1_0.models.GetAccessTokenResponseBody;
import com.aliyun.tea.TeaException;
import com.aliyun.teaopenapi.models.Config;
import lombok.SneakyThrows;

public class DingdingUtil {

    public static com.aliyun.dingtalkyida_1_0.Client createClient() throws Exception {
        Config config = new Config();
        config.protocol = "https";
        config.regionId = "central";
//        config.setHttpsProxy("http://10.228.0.116:8080");
        config.setHttpsProxy("http://jin.gu:Yyyswallow552*@10.228.0.116:8080");

        return new com.aliyun.dingtalkyida_1_0.Client(config);
    }
    public static com.aliyun.dingtalkoauth2_1_0.Client dingClient2() throws Exception {
        com.aliyun.teaopenapi.models.Config config = new com.aliyun.teaopenapi.models.Config();
        config.protocol = "https";
        config.regionId = "central";
//        config.setHttpsProxy("https://jin.gu:Yyyswallow550*@10.228.0.116:8080");
        return new com.aliyun.dingtalkoauth2_1_0.Client(config);
    }
    @SneakyThrows
    public static String getAccessToken(String appKey, String appSecret) {

        com.aliyun.dingtalkoauth2_1_0.Client client = dingClient2();
        com.aliyun.dingtalkoauth2_1_0.models.GetAccessTokenRequest getAccessTokenRequest = new com.aliyun.dingtalkoauth2_1_0.models.GetAccessTokenRequest()
                //公司token
                .setAppKey(appKey)
                .setAppSecret(appSecret);
        String accessToken=null;
        try {
            GetAccessTokenResponse accessTokenResponse = client.getAccessToken(getAccessTokenRequest);
            GetAccessTokenResponseBody body = accessTokenResponse.getBody();
             accessToken = body.accessToken;

        } catch (TeaException err) {
            err.printStackTrace();
        }
        return accessToken;
    }

}
