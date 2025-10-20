package io.github.mufengzz.yida.service.impl;

import cn.hutool.core.util.StrUtil;
import com.aliyun.dingtalkoauth2_1_0.Client;
import com.aliyun.teaopenapi.models.Config;
import io.github.mufengzz.yida.service.DingClientService;
import io.github.mufengzz.yida.service.NetProxyService;

import javax.annotation.Resource;

public class DefaultDingClientServiceImpl  implements DingClientService {
    @Resource
    NetProxyService netProxyService;

    public  com.aliyun.dingtalkoauth2_1_0.Client auth2Client() {
        com.aliyun.teaopenapi.models.Config config = new com.aliyun.teaopenapi.models.Config();
        config.protocol = "https";
        config.regionId = "central";
//        if (netProxyService.getHttpsNetProxy()!=null){
//            config.setHttpsProxy(netProxyService.getHttpsNetProxy());
//        }
        Client client = null;
        try {
            client = new Client(config);
        } catch (Exception e) {
            throw new RuntimeException(e);
        }
        return client;
    }
    public  com.aliyun.dingtalkyida_2_0.Client yida2Client() {
        com.aliyun.teaopenapi.models.Config config = new com.aliyun.teaopenapi.models.Config();
        config.protocol = "https";
        config.regionId = "central";
        if (netProxyService.getHttpsNetProxy()!=null){
            config.setHttpsProxy(netProxyService.getHttpsNetProxy());
        }
        com.aliyun.dingtalkyida_2_0.Client client = null;
        try {
            client = new com.aliyun.dingtalkyida_2_0.Client(config);
        } catch (Exception e) {
            throw new RuntimeException(e);
        }
        return client;
    }
    public  com.aliyun.dingtalkyida_1_0.Client yidaClient() {
        Config config = new Config();
        config.protocol = "https";
        config.regionId = "central";
        if (netProxyService.getHttpsNetProxy()!=null){
            config.setHttpsProxy(netProxyService.getHttpsNetProxy());
        }
        com.aliyun.dingtalkyida_1_0.Client client = null;
        try {
            client = new com.aliyun.dingtalkyida_1_0.Client(config);
        } catch (Exception e) {
            throw new RuntimeException(e);
        }
        return client;
    }




}
